document.addEventListener('DOMContentLoaded', function() {
    initHospitalData();
    initOutcomeChart();
    initUsageChart();
    initCategoryPieChart();
    initTriggersBarChart();
    initReferralTriggersChart();
    initHospitalBarChart();
});

const COLOR_RED = '#b80010';
const COLOR_GREY = '#444444';

let outcomeChartInstance = null;
let usageChartInstance = null;
let categoryPieChartInstance = null;
let triggersChartInstance = null;
let hospitalChartInstance = null;
let referralTriggersChartInstance = null;

let allHospitals = [];
let currentOutcomeState = { scope: 'overall', hospitalId: null };
let currentUsageState = { scope: 'overall', hospitalId: null };
let currentCategoryComplexity = 'COMPLEX';

async function initHospitalData() {
    try {
        const response = await fetch('/wbs/api/hospitals');
        if (response.ok) {
            allHospitals = await response.json();
            populateHtmlList('outcome-hospital-list', 'selectOutcomeHospital');
            populateHtmlList('usage-hospital-list', 'selectUsageHospital');
        }
    } catch (e) { console.error("Failed to load hospitals", e); }
}

function populateHtmlList(elementId, clickFunction) {
    const container = document.getElementById(elementId);
    if (!container) return;
    container.innerHTML = '';
    allHospitals.forEach(h => {
        const link = document.createElement('a');
        link.href = "javascript:void(0)";
        link.textContent = h.name;
        const safeName = h.name.replace(/'/g, "\\'");
        link.setAttribute('onclick', `${clickFunction}(${h.id}, '${safeName}')`);
        container.appendChild(link);
    });
}

function selectOutcomeScope(scope) {
    currentOutcomeState.scope = scope;
    currentOutcomeState.hospitalId = null;
    document.getElementById('outcome-filter-btn').textContent = "Filter: Overall ▼";
    initOutcomeChart();
}
function selectOutcomeHospital(id, name) {
    currentOutcomeState.scope = 'hospital';
    currentOutcomeState.hospitalId = id;
    document.getElementById('outcome-filter-btn').textContent = `Hospital: ${name} ▼`;
    initOutcomeChart();
}
function selectUsageScope(scope) {
    currentUsageState.scope = scope;
    currentUsageState.hospitalId = null;
    document.getElementById('usage-filter-btn').textContent = "Filter: Overall ▼";
    initUsageChart();
}
function selectUsageHospital(id, name) {
    currentUsageState.scope = 'hospital';
    currentUsageState.hospitalId = id;
    document.getElementById('usage-filter-btn').textContent = `Hospital: ${name} ▼`;
    initUsageChart();
}
function selectOutcomePeriod(value, text) {
    document.getElementById('outcome-period').value = value;
    document.getElementById('outcome-period-btn').textContent = `Period: ${text} ▼`;
    initOutcomeChart();
}
function selectUsagePeriod(value, text) {
    document.getElementById('usage-period').value = value;
    document.getElementById('usage-period-btn').textContent = `Period: ${text} ▼`;
    initUsageChart();
}

async function initOutcomeChart() {
    const period = document.getElementById('outcome-period').value;
    let query = `?period=${period}`;
    if (currentOutcomeState.scope === 'hospital' && currentOutcomeState.hospitalId) {
        query += `&hospitalId=${currentOutcomeState.hospitalId}`;
    }
    try {
        const response = await fetch(`/wbs/api/outcome-trend${query}`);
        const data = await response.json();
        renderOutcomeChart(data);
    } catch (e) { console.error('Error fetching outcome', e); }
}

function renderOutcomeChart(data) {
    const ctx = document.getElementById('outcomeChart').getContext('2d');
    const labels = [...new Set(data.map(d => moment(d.date || d.DATE).format('YYYY-MM-DD')))].sort();

    const complexData = labels.map(date => {
        const found = data.find(d => moment(d.date || d.DATE).format('YYYY-MM-DD') === date && (d.type || d.TYPE) === 'COMPLEX');
        return found ? (found.count || found.COUNT) : 0;
    });
    const nonComplexData = labels.map(date => {
        const found = data.find(d => moment(d.date || d.DATE).format('YYYY-MM-DD') === date && ((d.type || d.TYPE) === 'NON_COMPLEX'));
        return found ? (found.count || found.COUNT) : 0;
    });

    if (outcomeChartInstance) outcomeChartInstance.destroy();
    outcomeChartInstance = new Chart(ctx, {
        type: 'line',
        data: {
            labels: labels,
            datasets: [
                { label: 'Complex', data: complexData, borderColor: COLOR_RED, backgroundColor: COLOR_RED, borderWidth: 2, tension: 0.1 },
                { label: 'Non-complex', data: nonComplexData, borderColor: COLOR_GREY, backgroundColor: COLOR_GREY, borderWidth: 2, tension: 0.1 }
            ]
        },
        options: getCommonChartOptions('Count')
    });
}

async function initUsageChart() {
    const period = document.getElementById('usage-period').value;
    let query = `?period=${period}`;
    if (currentUsageState.scope === 'hospital' && currentUsageState.hospitalId) {
        query += `&hospitalId=${currentUsageState.hospitalId}`;
    }
    try {
        const response = await fetch(`/wbs/api/usage-trend${query}`);
        const data = await response.json();
        renderUsageChart(data);
    } catch (e) { console.error('Error fetching usage', e); }
}

function renderUsageChart(data) {
    const ctx = document.getElementById('usageChart').getContext('2d');
    const labels = [...new Set(data.map(d => moment(d.date || d.DATE).format('YYYY-MM-DD')))].sort();

    const liveData = labels.map(date => {
        const found = data.find(d => moment(d.date || d.DATE).format('YYYY-MM-DD') === date && String(d.type || d.TYPE) === 'false');
        return found ? (found.count || found.COUNT) : 0;
    });
    const educationData = labels.map(date => {
        const found = data.find(d => moment(d.date || d.DATE).format('YYYY-MM-DD') === date && String(d.type || d.TYPE) === 'true');
        return found ? (found.count || found.COUNT) : 0;
    });

    if (usageChartInstance) usageChartInstance.destroy();
    usageChartInstance = new Chart(ctx, {
        type: 'line',
        data: {
            labels: labels,
            datasets: [
                { label: 'Live Mode', data: liveData, borderColor: COLOR_RED, backgroundColor: COLOR_RED, borderWidth: 2, tension: 0.1 },
                { label: 'Education Mode', data: educationData, borderColor: COLOR_GREY, backgroundColor: COLOR_GREY, borderWidth: 2, tension: 0.1 }
            ]
        },
        options: getCommonChartOptions('Sessions')
    });
}

function getCommonChartOptions(yAxisTitle) {
    return {
        responsive: true,
        maintainAspectRatio: false,
        plugins: { legend: { position: 'top', align: 'end', labels: { usePointStyle: true, boxWidth: 10 } } },
        scales: {
            y: { beginAtZero: true, title: { display: true, text: yAxisTitle }, ticks: { stepSize: 1 } },
            x: { type: 'time', time: { unit: 'day', parser: 'YYYY-MM-DD', displayFormats: { day: 'MMM D' } }, grid: { display: false } }
        }
    };
}

// Category Pie Chart
async function initCategoryPieChart() {
    const periodBtn = document.getElementById('category-period');
    const period = periodBtn ? periodBtn.value : 'overall';
    try {
        const response = await fetch(`/wbs/api/category-distribution?complexity=${currentCategoryComplexity}&period=${period}`);
        const data = await response.json();
        renderCategoryPieChart(data);
    } catch (e) { console.error("Failed to load category data", e); }
}

function selectCategoryPeriod(value, text) {
    document.getElementById('category-period').value = value;
    document.getElementById('category-period-btn').textContent = `Period: ${text} ▼`;
    initCategoryPieChart();
}

function updateCategoryChart(complexity, label) {
    currentCategoryComplexity = complexity;
    document.getElementById('category-filter-btn').textContent = `Show: ${label} ▼`;
    initCategoryPieChart();
}

function getDynamicColors(count) {
    const baseColors = ['#b80010', '#444444', '#e60014', '#777777', '#8a000c', '#222222', '#ff6666'];
    let colors = [];
    for (let i = 0; i < count; i++) {
        colors.push(baseColors[i % baseColors.length]);
    }
    return colors;
}

function renderCategoryPieChart(data) {
    const ctx = document.getElementById('categoryPieChart').getContext('2d');
    const labels = Object.keys(data);
    const values = Object.values(data);
    const colors = getDynamicColors(labels.length);

    if (categoryPieChartInstance) categoryPieChartInstance.destroy();

    categoryPieChartInstance = new Chart(ctx, {
        type: 'pie',
        data: {
            labels: labels,
            datasets: [{
                data: values,
                backgroundColor: colors,
                borderColor: '#ffffff',
                borderWidth: 2
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: { legend: { position: 'right' } }
        }
    });
}

// Triggers Bar Chart
async function initTriggersBarChart() {
    const periodBtn = document.getElementById('triggers-period');
    const period = periodBtn ? periodBtn.value : 'overall';
    try {
        const response = await fetch(`/wbs/api/top-triggers?period=${period}`);
        const data = await response.json();
        renderTriggersBarChart(data);
    } catch (e) { console.error("Failed to load triggers", e); }
}

function selectTriggersPeriod(value, text) {
    document.getElementById('triggers-period').value = value;
    document.getElementById('triggers-period-btn').textContent = `Period: ${text} ▼`;
    initTriggersBarChart();
}

function renderTriggersBarChart(data) {
    const ctx = document.getElementById('triggersBarChart').getContext('2d');
    const labels = Object.keys(data);
    const values = Object.values(data);

    if (triggersChartInstance) triggersChartInstance.destroy();

    triggersChartInstance = new Chart(ctx, {
        type: 'bar',
        indexAxis: 'y',
        data: {
            labels: labels,
            datasets: [{
                label: 'Occurrences',
                data: values,
                backgroundColor: '#b80010',
                barThickness: 20
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: { legend: { display: false } },
            scales: {
                x: { beginAtZero: true, grid: { display: false }, ticks: { stepSize: 1 } },
                y: { grid: { display: false } }
            }
        }
    });
}

// Double Bar Chart
async function initHospitalBarChart() {
    const periodBtn = document.getElementById('hospital-period');
    const period = periodBtn ? periodBtn.value : 'overall';

    try {
        const response = await fetch(`/wbs/api/hospital-insights?period=${period}`);
        const data = await response.json();
        renderHospitalBarChart(data);
    } catch (e) {
        console.error("Failed to load hospital insights", e);
    }
}

function selectHospitalPeriod(value, text) {
    document.getElementById('hospital-period').value = value;
    document.getElementById('hospital-period-btn').textContent = `Period: ${text} ▼`;
    initHospitalBarChart();
}

function renderHospitalBarChart(data) {
    const ctx = document.getElementById('hospitalBarChart').getContext('2d');

    const hospitals = [...new Set(data.map(item => item.hospital))].sort();

    const complexData = hospitals.map(hospital => {
        const found = data.find(item => item.hospital === hospital && item.complexity === 'COMPLEX');
        return found ? found.count : 0;
    });

    const nonComplexData = hospitals.map(hospital => {
        const found = data.find(item => item.hospital === hospital && (item.complexity === 'NON_COMPLEX'));
        return found ? found.count : 0;
    });

    if (hospitalChartInstance) hospitalChartInstance.destroy();

    hospitalChartInstance = new Chart(ctx, {
        type: 'bar',
        data: {
            labels: hospitals,
            datasets: [
                {
                    label: 'Complex (Referrals)',
                    data: complexData,
                    backgroundColor: '#b80010',
                    barPercentage: 1.0,
                    categoryPercentage: 0.7
                },
                {
                    label: 'Non-Complex (Local)',
                    data: nonComplexData,
                    backgroundColor: '#999999',
                    barPercentage: 1.0,
                    categoryPercentage: 0.7
                }
            ]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                legend: { position: 'top', align: 'end' }
            },
            scales: {
                y: {
                    beginAtZero: true,
                    title: { display: true, text: 'Cases' },
                    ticks: { stepSize: 1 }
                },
                x: {
                    grid: { display: false }
                }
            }
        }
    });
}



//export btns
async function exportChartPDF(canvasId, fileName) {
    if (!window.jspdf) {
        alert("PDF library loading...");
        return;
    }

    const originalCanvas = document.getElementById(canvasId);
    if (!originalCanvas) return;

    const scale = 3;

    const highResCanvas = document.createElement('canvas');
    highResCanvas.width = originalCanvas.width * scale;
    highResCanvas.height = originalCanvas.height * scale;

    const ctx = highResCanvas.getContext('2d');

    ctx.scale(scale, scale);
    ctx.fillStyle = "#ffffff";
    ctx.fillRect(0, 0, highResCanvas.width / scale, highResCanvas.height / scale);

    ctx.drawImage(originalCanvas, 0, 0);

    const imgData = highResCanvas.toDataURL('image/jpeg', 1.0);

    const { jsPDF } = window.jspdf;
    const orientation = originalCanvas.width > originalCanvas.height ? 'landscape' : 'portrait';
    const pdf = new jsPDF(orientation, 'mm', 'a4');

    const pageWidth = pdf.internal.pageSize.getWidth();
    const pageHeight = pdf.internal.pageSize.getHeight();
    const margin = 10; // 留邊 10mm

    const maxImgWidth = pageWidth - (margin * 2);
    const maxImgHeight = pageHeight - (margin * 2);

    const imgRatio = highResCanvas.width / highResCanvas.height;

    let finalWidth = maxImgWidth;
    let finalHeight = finalWidth / imgRatio;

    if (finalHeight > maxImgHeight) {
        finalHeight = maxImgHeight;
        finalWidth = finalHeight * imgRatio;
    }

    const xOffset = (pageWidth - finalWidth) / 2;
    const yOffset = (pageHeight - finalHeight) / 2;

    pdf.addImage(imgData, 'JPEG', xOffset, yOffset, finalWidth, finalHeight);
    pdf.save(`${fileName}.pdf`);
}

function exportChartCSV(chartInstance, fileName) {
    if (!chartInstance) {
        console.error("Chart instance not found");
        return;
    }

    let csvContent = "data:text/csv;charset=utf-8,";
    const data = chartInstance.data;

    let header = ["Label"];
    data.datasets.forEach(dataset => {
        header.push(dataset.label ? `"${dataset.label}"` : "Value");
    });
    csvContent += header.join(",") + "\r\n";

    let labels = data.labels;
    labels.forEach((label, index) => {
        let row = [`"${label}"`];

        data.datasets.forEach(dataset => {
            let value = dataset.data[index];
            row.push(value);
        });
        csvContent += row.join(",") + "\r\n";
    });

    const encodedUri = encodeURI(csvContent);
    const link = document.createElement("a");
    link.setAttribute("href", encodedUri);
    link.setAttribute("download", `${fileName}.csv`);
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
}


// Referral Triggering Questions
async function initReferralTriggersChart() {
    const periodBtn = document.getElementById('referral-triggers-period');
    const period = periodBtn ? periodBtn.value : 'overall';

    try {
        const response = await fetch(`/wbs/api/referral-triggers?period=${period}`);
        const data = await response.json();
        renderReferralTriggersChart(data);
    } catch (e) {
        console.error("Failed to load referral trigger questions", e);
    }
}

function selectReferralTriggersPeriod(value, text) {
    document.getElementById('referral-triggers-period').value = value;
    document.getElementById('referral-triggers-period-btn')
        .textContent = `Period: ${text} ▼`;
    initReferralTriggersChart();
}

function renderReferralTriggersChart(data) {
    const ctx = document
        .getElementById('referralTriggersBarChart')
        .getContext('2d');

    const labels = Object.keys(data);
    const values = Object.values(data);

    if (referralTriggersChartInstance) {
        referralTriggersChartInstance.destroy();
    }

    referralTriggersChartInstance = new Chart(ctx, {
        type: 'bar',
        indexAxis: 'y',
        data: {
            labels,
            datasets: [{
                label: 'Times Triggered',
                data: values,
                backgroundColor: COLOR_RED,
                barThickness: 18
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: { legend: { display: false } },
            scales: {
                x: {
                    beginAtZero: true,
                    ticks: { stepSize: 1 },
                    grid: { display: false }
                },
                y: {
                    grid: { display: false }
                }
            }
        }
    });
}

document.addEventListener("DOMContentLoaded", () => {

    const map = L.map('heatmap').setView(
        [52.1307, -3.7837], // Wales centre
        7
    );

    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
        attribution: '© OpenStreetMap contributors'
    }).addTo(map);

    fetch('/wbs/heatmap-data')
        .then(res => res.json())
        .then(data => {

            const heatData = data.map(p => [
                p.latitude,
                p.longitude,
                p.count
            ]);

            L.heatLayer(heatData, {
                radius: 25,
                blur: 15,
                maxZoom: 10
            }).addTo(map);
        });
});