const form = document.querySelector('#calculator-form');
const num1Input = document.querySelector('#num1');
const num2Input = document.querySelector('#num2');
const submitButton = document.querySelector('.calculate-button');
const resultValue = document.querySelector('#result-value');
const resultExpression = document.querySelector('#result-expression');
const errorMessage = document.querySelector('#error-message');
const historyList = document.querySelector('#history-list');
const clearHistoryButton = document.querySelector('#clear-history');
const exampleButtons = document.querySelectorAll('[data-example]');

const storageKey = 'roman-calculator-history';
let history = loadHistory();
renderHistory();

form.addEventListener('submit', async (event) => {
    event.preventDefault();
    hideError();

    const payload = {
        num1: num1Input.value.trim(),
        operation: new FormData(form).get('operation'),
        num2: num2Input.value.trim()
    };

    if (!payload.num1 || !payload.num2) {
        showError('Введите оба числа');
        return;
    }

    setLoading(true);
    try {
        const response = await fetch('/api/calculate', {
            method: 'POST',
            headers: {'Content-Type': 'application/json'},
            body: JSON.stringify(payload)
        });
        const body = await response.json().catch(() => ({}));

        if (!response.ok) {
            throw new Error(body.message || 'Не удалось выполнить вычисление');
        }

        resultValue.textContent = body.result;
        resultExpression.textContent = `${formatExpressionForDisplay(body.expression)} = ${body.result}`;
        addHistoryItem(body);
    } catch (error) {
        resultValue.textContent = '—';
        resultExpression.textContent = 'Проверьте введенные данные и попробуйте снова';
        showError(error instanceof TypeError
            ? 'Сервер недоступен. Проверьте, что приложение запущено, и попробуйте снова'
            : error.message || 'Сервер недоступен');
    } finally {
        setLoading(false);
    }
});

exampleButtons.forEach((button) => {
    button.addEventListener('click', () => {
        const [num1, operation, num2] = button.dataset.example.split('|');
        num1Input.value = num1;
        num2Input.value = num2;
        const operationInput = document.querySelector(`input[name="operation"][value="${operation}"]`);
        if (operationInput) {
            operationInput.checked = true;
        }
        form.requestSubmit();
    });
});

clearHistoryButton.addEventListener('click', () => {
    history = [];
    saveHistory();
    renderHistory();
});

window.addEventListener('storage', (event) => {
    if (event.key === storageKey) {
        history = loadHistory();
        renderHistory();
    }
});

function addHistoryItem(calculation) {
    const savedHistory = loadHistory();
    history = [
        calculation,
        ...savedHistory.filter((item) => !isSameCalculation(item, calculation))
    ].slice(0, 6);
    saveHistory();
    renderHistory();
}

function isSameCalculation(left, right) {
    return left.expression === right.expression && left.result === right.result;
}

function formatExpressionForDisplay(expression) {
    return expression
        .replace(/ \* /g, ' × ')
        .replace(/ \/ /g, ' ÷ ');
}

function renderHistory() {
    historyList.replaceChildren();

    if (history.length === 0) {
        const emptyItem = document.createElement('li');
        emptyItem.className = 'empty-history';
        emptyItem.textContent = 'История пока пуста';
        historyList.append(emptyItem);
        return;
    }

    history.forEach((calculation) => {
        const item = document.createElement('li');
        const expression = document.createElement('span');
        const result = document.createElement('span');

        expression.className = 'history-expression';
        result.className = 'history-result';
        expression.textContent = formatExpressionForDisplay(calculation.expression);
        result.textContent = `= ${calculation.result}`;

        item.append(expression, result);
        historyList.append(item);
    });
}

function loadHistory() {
    try {
        const saved = JSON.parse(localStorage.getItem(storageKey) || '[]');
        if (!Array.isArray(saved)) {
            return [];
        }
        return saved
            .filter((item) => item && typeof item.expression === 'string' && typeof item.result === 'string')
            .slice(0, 6);
    } catch {
        return [];
    }
}

function saveHistory() {
    try {
        localStorage.setItem(storageKey, JSON.stringify(history));
    } catch {
        // История является необязательной функцией интерфейса.
    }
}

function setLoading(isLoading) {
    submitButton.disabled = isLoading;
    submitButton.querySelector('span').textContent = isLoading ? 'Вычисляем…' : 'Вычислить';
}

function showError(message) {
    errorMessage.textContent = message;
    errorMessage.hidden = false;
}

function hideError() {
    errorMessage.textContent = '';
    errorMessage.hidden = true;
}
