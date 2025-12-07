document.addEventListener('DOMContentLoaded', function() {
    initOutcomeChart();
    initUsageChart();
    setupFilters();
});

const COLOR_RED = '#b80010';
const COLOR_GREY = '#444444';
let outcomeChartInstance = null;
let usageChartInstance = null;

// --- 1. Fetch & Render Outcome Chart ---
async function initOutcomeChart() {
    const period = document.getElementById('outcome-period').value;

    try {
        console.log(`Fetching Outcome Data for period: ${period}...`);
        const response = await fetch(`/wbs/api/outcome-trend?period=${period}`);

        if (!response.ok) throw new Error(`HTTP error! status: ${response.status}`);

        const data = await response.json();
        console.log("Outcome Raw Data:", data);

        if (!data || data.length === 0) {
            console.warn("No outcome data received.");
            return;
        }

        renderOutcomeChart(data);
    } catch (error) {
        console.error('Error fetching outcome data:', error);
    }
}

function renderOutcomeChart(data) {
    const ctx = document.getElementById('outcomeChart').getContext('2d');

    const labels = [...new Set(data.map(item => {
        const rawDate = item.date || item.DATE;
        return moment(rawDate).format('YYYY-MM-DD');
    }))].sort();

    console.log("Outcome Chart Labels:", labels);

    const complexData = labels.map(date => {
        const found = data.find(d => {
            const dDate = moment(d.date || d.DATE).format('YYYY-MM-DD');
            const dType = d.type || d.TYPE;
            return dDate === date && dType === 'COMPLEX';
        });
        return found ? (found.count || found.COUNT) : 0;
    });

    const nonComplexData = labels.map(date => {
        const found = data.find(d => {
            const dDate = moment(d.date || d.DATE).format('YYYY-MM-DD');
            const dType = d.type || d.TYPE;
            return dDate === date && (dType === 'NON_COMPLEX' || dType === 'NON-COMPLEX');
        });
        return found ? (found.count || found.COUNT) : 0;
    });

    if (outcomeChartInstance) outcomeChartInstance.destroy();

    outcomeChartInstance = new Chart(ctx, {
        type: 'line',
        data: {
            labels: labels,
            datasets: [
                {
                    label: 'Complex',
                    data: complexData,
                    borderColor: COLOR_RED,
                    backgroundColor: COLOR_RED,
                    borderWidth: 2,
                    tension: 0.1,
                    pointStyle: 'rect'
                },
                {
                    label: 'Non-complex',
                    data: nonComplexData,
                    borderColor: COLOR_GREY,
                    backgroundColor: COLOR_GREY,
                    borderWidth: 2,
                    tension: 0.1,
                    pointStyle: 'rect'
                }
            ]
        },
        options: getCommonChartOptions('Count')
    });
}

// --- 2. Fetch & Render Usage Chart ---
async function initUsageChart() {
    const period = document.getElementById('usage-period').value;

    try {
        console.log(`Fetching Usage Data for period: ${period}...`);
        const response = await fetch(`/wbs/api/usage-trend?period=${period}`);

        if (!response.ok) throw new Error(`HTTP error! status: ${response.status}`);

        const data = await response.json();
        console.log("Usage Raw Data:", data);

        if (!data || data.length === 0) {
            console.warn("No usage data received.");
            return;
        }

        renderUsageChart(data);
    } catch (error) {
        console.error('Error fetching usage data:', error);
    }
}

function renderUsageChart(data) {
    const ctx = document.getElementById('usageChart').getContext('2d');

    const labels = [...new Set(data.map(item => {
        const rawDate = item.date || item.DATE;
        return moment(rawDate).format('YYYY-MM-DD');
    }))].sort();

    console.log("Usage Chart Labels:", labels);

    const liveData = labels.map(date => {
        const found = data.find(d => {
            const dDate = moment(d.date || d.DATE).format('YYYY-MM-DD');
            const dType = d.type !== undefined ? d.type : d.TYPE;
            return dDate === date && (dType === false || dType === 0 || dType === 'false');
        });
        return found ? (found.count || found.COUNT) : 0;
    });

    const educationData = labels.map(date => {
        const found = data.find(d => {
            const dDate = moment(d.date || d.DATE).format('YYYY-MM-DD');
            const dType = d.type !== undefined ? d.type : d.TYPE;
            return dDate === date && (dType === true || dType === 1 || dType === 'true');
        });
        return found ? (found.count || found.COUNT) : 0;
    });

    if (usageChartInstance) usageChartInstance.destroy();

    usageChartInstance = new Chart(ctx, {
        type: 'line',
        data: {
            labels: labels,
            datasets: [
                {
                    label: 'Live Mode',
                    data: liveData,
                    borderColor: COLOR_RED,
                    backgroundColor: COLOR_RED,
                    borderWidth: 2,
                    tension: 0.1,
                    pointStyle: 'rect'
                },
                {
                    label: 'Education Mode',
                    data: educationData,
                    borderColor: COLOR_GREY,
                    backgroundColor: COLOR_GREY,
                    borderWidth: 2,
                    tension: 0.1,
                    pointStyle: 'rect'
                }
            ]
        },
        options: getCommonChartOptions('Sessions')
    });
}

// --- Helper Functions ---
function getCommonChartOptions(yAxisTitle) {
    return {
        responsive: true,
        maintainAspectRatio: false,
        plugins: {
            legend: {
                position: 'top',
                align: 'end',
                labels: { usePointStyle: true, boxWidth: 10 }
            }
        },
        scales: {
            y: {
                beginAtZero: true,
                title: { display: true, text: yAxisTitle },
                ticks: { stepSize: 1 }
            },
            x: {
                type: 'time',
                time: {
                    unit: 'day',
                    parser: 'YYYY-MM-DD',
                    tooltipFormat: 'll',
                    displayFormats: {
                        day: 'MMM D'
                    }
                },
                title: { display: true, text: 'Date' },
                grid: { display: false }
            }
        }
    };
}

function setupFilters() {
    const outcomePeriod = document.getElementById('outcome-period');
    const usagePeriod = document.getElementById('usage-period');

    if(outcomePeriod) outcomePeriod.addEventListener('change', initOutcomeChart);
    if(usagePeriod) usagePeriod.addEventListener('change', initUsageChart);
}