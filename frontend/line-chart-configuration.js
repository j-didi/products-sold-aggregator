function updateLineCharts(jsonData) {
    const dataPoints = getDataPoints(jsonData);

    const ctx = document.getElementById('products-chart').getContext('2d');

    new Chart(ctx, {
        type: 'line',
        plugins: [getChartBorderPlugin(), ChartDataLabels],
        data: {
            datasets: [getDataSets(dataPoints)]
        }, options: getOptions(dataPoints)
    });

}

function getDataPoints(jsonData) {
    return jsonData.items.map(item => {
        const dateISO = item.event_date.replace(/(\d{4})(\d{2})(\d{2})/, '$1-$2-$3');
        return {x: new Date(dateISO), y: item.total_value};
    }).sort((a, b) => a.x - b.x);
}

function getChartBorderPlugin() {
    return {
        id: 'chartBorder',
        afterDraw(chart, args, options) {
            const {ctx, chartArea} = chart;
            if (!chartArea) return;

            ctx.save();
            ctx.strokeStyle = options.color || 'rgba(255, 255, 255, 0.08)';
            ctx.lineWidth = options.width || 1;
            ctx.strokeRect(
                chartArea.left,
                chartArea.top,
                chartArea.right - chartArea.left,
                chartArea.bottom - chartArea.top
            );
            ctx.restore();
        }
    };
}

function getOptions() {
    return {
        interaction: {mode: 'index', intersect: false},
        plugins: {legend: {display: false}, datalabels: getDataLabesConfig()},
        scales: {x: getXAxisConfig(), y: getYAxisConfig()}
    }
}

function getDataSets(dataPoints) {
    return {
        data: dataPoints,
        fill: 'origin',
        tension: 0.35,
        cubicInterpolationMode: 'monotone',
        backgroundColor: (ctx) => {
            const {chart} = ctx;
            const gradient = chart.ctx.createLinearGradient(0, 0, 0, chart.height);
            gradient.addColorStop(0, 'rgba(25, 135, 84, 0.35)');
            gradient.addColorStop(1, 'rgba(25, 135, 84, 0.05)');
            return gradient;
        },
        borderWidth: 2,
        borderColor: 'rgba(25, 135, 84, 1)',
        pointRadius: 3,
        pointHoverRadius: 6,
        pointBorderWidth: 2,
        pointBackgroundColor: '#198754',
        pointBorderColor: '#1f2d28'
    };
}

function getDataLabesConfig() {
    return {
        backgroundColor: 'rgba(33, 37, 41)',
        borderColor: 'rgba(25, 135, 84)',
        color: 'rgba(255, 255, 255)',
        opacity: (ctx) => ctx.active ? 1 : 0.75, interaction: {mode: 'index', intersect: false},
        formatter: (value) => typeof value === 'object' ? value.y : value,
        borderWidth: 1,
        borderRadius: 6,
        font: {size: 12, weight: '600'},
        padding: {top: 0, bottom: 0, left: 0, right: 0},
        clamp: true,
        clip: true,
        anchor: 'end',
        offset: 6,
        align: (ctx) => {
            const index = ctx.dataIndex;
            const last = ctx.dataset.data.length - 1;
            if (index === 0) return 'right';
            if (index === last) return 'left';
            return 'center';
        }
    }
}

function getXAxisConfig() {
    return {
        title: {display: false},
        type: 'timeseries',
        time: {unit: 'day', tooltipFormat: 'yyyy-MM-dd'},
        grid: {
            drawBorder: false,
            drawTicks: false,
            color: 'rgba(255, 255, 255, 0.08)'
        },
        ticks: {
            color: '#adb5bd',
            maxTicksLimit: 10,
            padding: 15,
            align: 'inner'
        }
    }
}

function getYAxisConfig() {
    return {
        title: {display: false},
        beginAtZero: true,
        marginTop: 10,
        grid: {
            color: 'rgba(255, 255, 255, 0.08)',
            drawTicks: false
        },
        ticks: {
            display: false
        }
    }
}