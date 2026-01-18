let charts = { value: null, quantity: null };
let loader;
let anyItemForTables = false;
let alreadyRunOnce = false;
const API_URL = "http://localhost:4566/restapis/kodfu2cdnm/prod/_user_request_/products/ranked-by-";

function configureRankDatePicker() {
    const field = document.getElementById('rank-date');

    const today = new Date(
        new Date().toLocaleString('en-US', { timeZone: 'America/Sao_Paulo' }));

    const todayIso =
        today.getFullYear() + '-' +
        String(today.getMonth() + 1).padStart(2, '0') + '-' +
        String(today.getDate()).padStart(2, '0');

    field.value = todayIso;
    field.max = todayIso;

    field.addEventListener('change', async () => {
        await callServices();
    });
}

async function loadData(type) {

    if (!alreadyRunOnce) {
        loader = document.getElementsByClassName('loading-overlay')[0];
        loader.style.display = 'flex';
    }

    const isValue = type === 'value';
    const dateInput = document.getElementById('rank-date').value.replace(/-/g, '');

    try {
        let url = `${API_URL}${type}?date=${dateInput}&limit=5&ascending=false`;

        const response = await fetch(url);
        const data = await response.json();

        anyItemForTables = data.items != null && data.items.length > 0;

        const labels = data.items.map(i => i.product_name);
        const values = data.items.map(i => i[isValue ? 'total_value' : 'quantity']);

        renderTable(isValue ? 'table-ranking-by-value' : 'table-ranking-by-quantity', data.items, isValue);
        updateDoughnutCharts(type, isValue ? 'chart-ranking-by-value' : 'chart-ranking-by-quantity', labels, values);


    } catch (error) {
        console.error("Error loading data:", error);
    } finally {
        if (alreadyRunOnce && loader) {
            loader.style.display = 'none';
            loader = null;
        }
    }
}

function renderTable(tableId, items, isValue) {
    const table = document.getElementById(tableId);
    table.innerHTML = "";

    items.forEach(item => {
        const displayValue = isValue ? `R$: ${item.total_value.toFixed(2)}` : item.quantity;
        table.innerHTML += `
            <tr>
                <td>${item.product_name}</td>
                <td class="text-end">${displayValue}</td>
            </tr>`;
    });
}

async function sleep(ms) {
    await new Promise(resolve => setTimeout(resolve, ms));
}

async function callServices() {
    await loadData('value');
    alreadyRunOnce = true;
    await loadData('quantity');
    hideTables();
}

function configureDropDownsValidationMessage() {
    configureDropDownValidationMessage('product-select', 'Please choose a Product');
    configureDropDownValidationMessage('sort-selector', 'Please choose a Sorting Criteria');
}

function configureDropDownValidationMessage(id, message) {
    const select = document.getElementById(id);
    select.oninvalid = function () {
        this.setCustomValidity(message);
    };
    select.oninput = function () {
        this.setCustomValidity('');
    };
}

function hideTables() {
    if (!anyItemForTables) {
        document.getElementById('pills-tabContent').style.display = 'none'
        document.getElementById('no-data').style.display = ''
    } else {
        document.getElementById('pills-tabContent').style.display = ''
        document.getElementById('no-data').style.display = 'none'
    }
}

window.onload = async () => {
    configureRankDatePicker();
    configureDropDownsValidationMessage();

    while (true) {
        await callServices();
        await sleep(10000);
    }
};

