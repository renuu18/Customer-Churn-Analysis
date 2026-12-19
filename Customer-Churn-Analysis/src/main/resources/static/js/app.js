/**
 * Customer Churn Analysis System - Client JavaScript
 */

document.addEventListener('DOMContentLoaded', function () {
    // Auto-calculate Total Charges in Customer Form
    const monthlyInput = document.getElementById('monthlyCharges');
    const tenureInput = document.getElementById('tenureMonths');
    const totalInput = document.getElementById('totalCharges');

    function calculateTotal() {
        if (monthlyInput && tenureInput && totalInput) {
            const monthly = parseFloat(monthlyInput.value) || 0;
            const tenure = parseInt(tenureInput.value) || 0;
            const effectiveTenure = Math.max(tenure, 1);
            if (monthly > 0 && (!totalInput.value || parseFloat(totalInput.value) === 0)) {
                totalInput.value = (monthly * effectiveTenure).toFixed(2);
            }
        }
    }

    if (monthlyInput && tenureInput) {
        monthlyInput.addEventListener('blur', calculateTotal);
        tenureInput.addEventListener('blur', calculateTotal);
    }

    // Auto dismiss flash alerts after 5 seconds
    const alerts = document.querySelectorAll('.alert-dismissible');
    alerts.forEach(function (alert) {
        setTimeout(function () {
            const bsAlert = bootstrap.Alert.getOrCreateInstance(alert);
            if (bsAlert) {
                bsAlert.close();
            }
        }, 5000);
    });
});

/**
 * Helper to initialize Dashboard Charts via Chart.js
 */
function initDashboardCharts(data) {
    if (!window.Chart || !data) return;

    // 1. Churn Ratio Doughnut Chart
    const churnCtx = document.getElementById('churnRatioChart');
    if (churnCtx) {
        new Chart(churnCtx, {
            type: 'doughnut',
            data: {
                labels: ['Churned Customers', 'Retained Customers'],
                datasets: [{
                    data: [data.churned, data.retained],
                    backgroundColor: ['#ef4444', '#10b981'],
                    hoverBackgroundColor: ['#dc2626', '#059669'],
                    borderWidth: 2,
                    borderColor: '#ffffff'
                }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                plugins: {
                    legend: {
                        position: 'bottom',
                        labels: { boxWidth: 14, font: { size: 12 } }
                    },
                    tooltip: {
                        callbacks: {
                            label: function (context) {
                                const total = data.churned + data.retained;
                                const val = context.parsed;
                                const pct = total > 0 ? ((val / total) * 100).toFixed(1) : 0;
                                return `${context.label}: ${val} (${pct}%)`;
                            }
                        }
                    }
                },
                cutout: '70%'
            }
        });
    }

    // 2. Churn by Contract Type Bar Chart
    const contractCtx = document.getElementById('contractChurnChart');
    if (contractCtx && data.contracts) {
        const labels = data.contracts.map(c => c.category);
        const churnedCounts = data.contracts.map(c => c.churnedCount);
        const retainedCounts = data.contracts.map(c => c.retainedCount);

        new Chart(contractCtx, {
            type: 'bar',
            data: {
                labels: labels,
                datasets: [
                    {
                        label: 'Churned',
                        data: churnedCounts,
                        backgroundColor: '#ef4444'
                    },
                    {
                        label: 'Retained',
                        data: retainedCounts,
                        backgroundColor: '#10b981'
                    }
                ]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                scales: {
                    x: { stacked: true },
                    y: { stacked: true, beginAtZero: true }
                },
                plugins: {
                    legend: { position: 'bottom' }
                }
            }
        });
    }

    // 3. Churn by Payment Method
    const paymentCtx = document.getElementById('paymentChurnChart');
    if (paymentCtx && data.payments) {
        const labels = data.payments.map(p => p.category);
        const churnRates = data.payments.map(p => p.churnRate);

        new Chart(paymentCtx, {
            type: 'bar',
            data: {
                labels: labels,
                datasets: [{
                    label: 'Churn Rate (%)',
                    data: churnRates,
                    backgroundColor: ['#f87171', '#fb923c', '#60a5fa', '#34d399']
                }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                scales: {
                    y: {
                        beginAtZero: true,
                        max: 100,
                        ticks: {
                            callback: value => value + '%'
                        }
                    }
                },
                plugins: {
                    legend: { display: false }
                }
            }
        });
    }

    // 4. Churn by Internet Service
    const internetCtx = document.getElementById('internetChurnChart');
    if (internetCtx && data.internet) {
        const labels = data.internet.map(i => i.category);
        const churnRates = data.internet.map(i => i.churnRate);

        new Chart(internetCtx, {
            type: 'bar',
            data: {
                labels: labels,
                datasets: [{
                    label: 'Churn Rate (%)',
                    data: churnRates,
                    backgroundColor: '#8b5cf6'
                }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                scales: {
                    y: {
                        beginAtZero: true,
                        max: 100,
                        ticks: {
                            callback: value => value + '%'
                        }
                    }
                },
                plugins: {
                    legend: { display: false }
                }
            }
        });
    }
}
