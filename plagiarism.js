// API Configuration
const API_URL = 'http://localhost:8080/api/compare';

// DOM Elements
const code1Textarea = document.getElementById('code1');
const code2Textarea = document.getElementById('code2');
const lineCount1 = document.getElementById('lineCount1');
const lineCount2 = document.getElementById('lineCount2');
const analyzeBtn = document.getElementById('analyzeBtn');
const clearBtn = document.getElementById('clearBtn');
const loadingIndicator = document.getElementById('loadingIndicator');
const resultsSection = document.getElementById('resultsSection');
const scoreValue = document.getElementById('scoreValue');
const scoreCircle = document.getElementById('scoreCircle');
const matchCount = document.getElementById('matchCount');
const totalLines1 = document.getElementById('totalLines1');
const totalLines2 = document.getElementById('totalLines2');
const verdict = document.getElementById('verdict');
const codeDisplay1 = document.getElementById('codeDisplay1');
const codeDisplay2 = document.getElementById('codeDisplay2');

// Chart instances
let pieChart = null;
let barChart = null;

// Update line counts
function updateLineCounts() {
    const lines1 = code1Textarea.value.split('\n').length;
    const lines2 = code2Textarea.value.split('\n').length;
    
    lineCount1.textContent = `${lines1} line${lines1 !== 1 ? 's' : ''}`;
    lineCount2.textContent = `${lines2} line${lines2 !== 1 ? 's' : ''}`;
}

// Event listeners for line count updates
code1Textarea.addEventListener('input', updateLineCounts);
code2Textarea.addEventListener('input', updateLineCounts);

// Clear button functionality
clearBtn.addEventListener('click', () => {
    code1Textarea.value = '';
    code2Textarea.value = '';
    updateLineCounts();
    resultsSection.classList.add('hidden');
});

// Analyze button functionality
analyzeBtn.addEventListener('click', async () => {
    const code1 = code1Textarea.value.trim();
    const code2 = code2Textarea.value.trim();
    
    // Validation
    if (!code1 || !code2) {
        alert('Please paste both code snippets before analyzing!');
        return;
    }
    
    // Show loading, hide results
    loadingIndicator.classList.remove('hidden');
    resultsSection.classList.add('hidden');
    analyzeBtn.disabled = true;
    
    try {
        // Call API
        const response = await fetch(API_URL, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify({
                code1: code1,
                code2: code2
            })
        });
        
        if (!response.ok) {
            throw new Error(`HTTP error! status: ${response.status}`);
        }
        
        const data = await response.json();
        
        // Display results
        displayResults(data, code1, code2);
        
    } catch (error) {
        console.error('Error:', error);
        alert('Error analyzing code. Make sure the Java server is running on port 8080.\n\nError: ' + error.message);
    } finally {
        loadingIndicator.classList.add('hidden');
        analyzeBtn.disabled = false;
    }
});

// Display results
function displayResults(data, code1, code2) {
    // Update similarity score
    const similarity = parseFloat(data.similarity);
    scoreValue.textContent = `${similarity.toFixed(1)}%`;
    
    // Update score circle gradient
    const angle = (similarity / 100) * 360;
    scoreCircle.style.setProperty('--score-angle', `${angle}deg`);
    
    // Update color based on similarity
    let color;
    if (similarity >= 80) {
        color = '#ef4444'; // danger
    } else if (similarity >= 50) {
        color = '#f59e0b'; // warning
    } else {
        color = '#10b981'; // success
    }
    scoreCircle.style.background = `conic-gradient(
        ${color} 0deg,
        ${color} ${angle}deg,
        #334155 ${angle}deg
    )`;
    
    // Update details
    matchCount.textContent = data.matchCount;
    totalLines1.textContent = data.totalLines1;
    totalLines2.textContent = data.totalLines2;
    
    // Update verdict
    if (similarity >= 80) {
        verdict.textContent = '⚠️ HIGH SIMILARITY - Possible plagiarism detected!';
        verdict.className = 'verdict high';
    } else if (similarity >= 50) {
        verdict.textContent = '⚡ MODERATE SIMILARITY - Further investigation recommended.';
        verdict.className = 'verdict moderate';
    } else {
        verdict.textContent = '✅ LOW SIMILARITY - Codes appear to be original.';
        verdict.className = 'verdict low';
    }
    
    // Create charts
    createCharts(data);
    
    // Display side-by-side comparison
    displayComparison(code1, code2, data.matchingLines);
    
    // Show results section
    resultsSection.classList.remove('hidden');
    
    // Smooth scroll to results
    resultsSection.scrollIntoView({ behavior: 'smooth', block: 'start' });
}

// Create charts
function createCharts(data) {
    const similarity = parseFloat(data.similarity);
    const different = 100 - similarity;
    
    // Destroy existing charts
    if (pieChart) pieChart.destroy();
    if (barChart) barChart.destroy();
    
    // Pie Chart
    const pieCtx = document.getElementById('pieChart').getContext('2d');
    pieChart = new Chart(pieCtx, {
        type: 'doughnut',
        data: {
            labels: ['Similar', 'Different'],
            datasets: [{
                data: [similarity, different],
                backgroundColor: [
                    similarity >= 80 ? '#ef4444' : similarity >= 50 ? '#f59e0b' : '#10b981',
                    '#334155'
                ],
                borderWidth: 0
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: true,
            plugins: {
                legend: {
                    position: 'bottom',
                    labels: {
                        color: '#f1f5f9',
                        font: {
                            size: 14
                        },
                        padding: 20
                    }
                },
                tooltip: {
                    callbacks: {
                        label: function(context) {
                            return context.label + ': ' + context.parsed.toFixed(1) + '%';
                        }
                    }
                }
            }
        }
    });
    
    // Bar Chart
    const barCtx = document.getElementById('barChart').getContext('2d');
    barChart = new Chart(barCtx, {
        type: 'bar',
        data: {
            labels: ['Code 1 Lines', 'Code 2 Lines', 'Matching Lines'],
            datasets: [{
                label: 'Line Count',
                data: [data.totalLines1, data.totalLines2, data.matchCount],
                backgroundColor: [
                    '#6366f1',
                    '#8b5cf6',
                    similarity >= 80 ? '#ef4444' : similarity >= 50 ? '#f59e0b' : '#10b981'
                ],
                borderWidth: 0,
                borderRadius: 10
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: true,
            plugins: {
                legend: {
                    display: false
                },
                tooltip: {
                    callbacks: {
                        label: function(context) {
                            return 'Lines: ' + context.parsed.y;
                        }
                    }
                }
            },
            scales: {
                y: {
                    beginAtZero: true,
                    ticks: {
                        color: '#94a3b8',
                        font: {
                            size: 12
                        }
                    },
                    grid: {
                        color: '#334155'
                    }
                },
                x: {
                    ticks: {
                        color: '#94a3b8',
                        font: {
                            size: 12
                        }
                    },
                    grid: {
                        display: false
                    }
                }
            }
        }
    });
}

// Display side-by-side comparison with highlighting
function displayComparison(code1, code2, matchingLines) {
    const lines1 = code1.split('\n');
    const lines2 = code2.split('\n');
    const matchingSet1 = new Set(matchingLines.code1);
    const matchingSet2 = new Set(matchingLines.code2);
    
    // Display code 1
    codeDisplay1.innerHTML = lines1.map((line, index) => {
        const isMatching = matchingSet1.has(index);
        return `
            <div class="code-line ${isMatching ? 'highlight' : ''}">
                <span class="line-number">${index + 1}</span>
                <span class="line-content">${escapeHtml(line) || ' '}</span>
            </div>
        `;
    }).join('');
    
    // Display code 2
    codeDisplay2.innerHTML = lines2.map((line, index) => {
        const isMatching = matchingSet2.has(index);
        return `
            <div class="code-line ${isMatching ? 'highlight' : ''}">
                <span class="line-number">${index + 1}</span>
                <span class="line-content">${escapeHtml(line) || ' '}</span>
            </div>
        `;
    }).join('');
}

// Escape HTML to prevent XSS
function escapeHtml(text) {
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}

// Initialize
updateLineCounts();

// Add sample code button for demo (optional)
function loadSampleCode() {
    const sample1 = `public class Calculator {
    private int result;
    
    public Calculator() {
        this.result = 0;
    }
    
    public int add(int a, int b) {
        result = a + b;
        return result;
    }
    
    public int subtract(int a, int b) {
        result = a - b;
        return result;
    }
    
    public int multiply(int a, int b) {
        result = a * b;
        return result;
    }
    
    public int divide(int a, int b) {
        if (b == 0) {
            throw new ArithmeticException("Division by zero");
        }
        result = a / b;
        return result;
    }
    
    public int getResult() {
        return result;
    }
}`;

    const sample2 = `public class Calculator {
    private int answer;
    
    public Calculator() {
        this.answer = 0;
    }
    
    public int add(int x, int y) {
        answer = x + y;
        return answer;
    }
    
    public int subtract(int x, int y) {
        answer = x - y;
        return answer;
    }
    
    public int multiply(int x, int y) {
        answer = x * y;
        return answer;
    }
    
    public int divide(int x, int y) {
        if (y == 0) {
            throw new ArithmeticException("Cannot divide by zero");
        }
        answer = x / y;
        return answer;
    }
    
    public int getAnswer() {
        return answer;
    }
}`;

    code1Textarea.value = sample1;
    code2Textarea.value = sample2;
    updateLineCounts();
}

// Expose loadSampleCode for console testing
window.loadSampleCode = loadSampleCode;

console.log('%c🔍 Code Plagiarism Detector Ready!', 'color: #6366f1; font-size: 16px; font-weight: bold;');
console.log('%cTip: Use window.loadSampleCode() to load sample code for testing', 'color: #94a3b8; font-size: 12px;');
