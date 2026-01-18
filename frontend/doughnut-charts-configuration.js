const CHART_COLORS = [
    { fill: 'rgba(25, 135, 84, 0.2)', border: 'rgba(25, 135, 84, 0.8)' }, // Success
    { fill: 'rgba(13, 110, 253, 0.2)', border: 'rgba(13, 110, 253, 0.8)' }, // Primary
    { fill: 'rgba(220, 53, 69, 0.2)', border: 'rgba(220, 53, 69, 0.8)' }, // Danger
    { fill: 'rgba(255, 193, 7, 0.2)', border: 'rgba(255, 193, 7, 0.8)' },  // Warning
    { fill: 'rgba(13, 202, 240, 0.2)', border: 'rgba(13, 202, 240, 0.8)' }  // Info
];

function updateDoughnutCharts(type, canvasId, labels, values) {

    if (charts[type]) {
        charts[type].data.labels = labels;
        charts[type].data.datasets[0].data = values;
        return charts[type].update();
    }

    const context = document.getElementById(canvasId).getContext('2d');

    charts[type] = new Chart(context, {
        type: 'doughnut',
        data: {
            labels,
            datasets: [{
                data: values,
                backgroundColor: CHART_COLORS.map(c => c.fill),
                borderColor: CHART_COLORS.map(c => c.border),
                borderWidth: 1,
                hoverOffset: 10,
                radius: '90%'
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                legend: {
                    position: 'left',
                    labels: { color: '#dee2e6', boxWidth: 14, padding: 18 }
                },
                tooltip: {
                    backgroundColor: 'rgba(33, 37, 41, 0.9)',
                    borderColor: '#495057',
                    borderWidth: 1
                }
            },
            animation: { duration: 600 }
        }
    });
}