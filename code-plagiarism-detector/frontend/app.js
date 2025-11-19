// ===== Configuration =====
const API_URL = 'http://localhost:8080/api/compare';

// ===== DOM Elements =====
const code1Input = document.getElementById('code1');
const code2Input = document.getElementById('code2');
const fileName1Input = document.getElementById('fileName1');
const fileName2Input = document.getElementById('fileName2');
const lines1Span = document.getElementById('lines1');
const lines2Span = document.getElementById('lines2');

const compareBtn = document.getElementById('compareBtn');
const clearBtn = document.getElementById('clearBtn');
const loadSampleBtn = document.getElementById('loadSampleBtn');

const loadingIndicator = document.getElementById('loadingIndicator');
const resultsSection = document.getElementById('resultsSection');

// ===== Global Variables =====
let similarityChart = null;

// ===== Event Listeners =====
code1Input.addEventListener('input', () => updateLineCount(code1Input, lines1Span));
code2Input.addEventListener('input', () => updateLineCount(code2Input, lines2Span));

compareBtn.addEventListener('click', analyzeCode);
clearBtn.addEventListener('click', clearAll);
loadSampleBtn.addEventListener('click', loadSampleCode);

// Initialize line counts
updateLineCount(code1Input, lines1Span);
updateLineCount(code2Input, lines2Span);

// ===== Functions =====

/**
 * Update line count display
 */
function updateLineCount(textarea, countElement) {
    const lines = textarea.value.split('\n').length;
    countElement.textContent = lines;
}

/**
 * Clear all inputs and results
 */
function clearAll() {
    code1Input.value = '';
    code2Input.value = '';
    fileName1Input.value = 'Student 1';
    fileName2Input.value = 'Student 2';
    updateLineCount(code1Input, lines1Span);
    updateLineCount(code2Input, lines2Span);
    resultsSection.style.display = 'none';
}

/**
 * Load sample code for demonstration
 */
function loadSampleCode() {
    const sample1 = `public class BubbleSort {
    public static void bubbleSort(int[] arr) {
        int n = arr.length;
        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - i - 1; j++) {
                if (arr[j] > arr[j + 1]) {
                    // Swap arr[j] and arr[j+1]
                    int temp = arr[j];
                    arr[j] = arr[j + 1];
                    arr[j + 1] = temp;
                }
            }
        }
    }

    public static void main(String[] args) {
        int[] data = {64, 34, 25, 12, 22, 11, 90};
        bubbleSort(data);
        System.out.println("Sorted array:");
        for (int num : data) {
            System.out.print(num + " ");
        }
    }
}`;

    const sample2 = `public class BubbleSortAlgorithm {
    public static void sortArray(int[] array) {
        int length = array.length;
        for (int i = 0; i < length - 1; i++) {
            for (int j = 0; j < length - i - 1; j++) {
                if (array[j] > array[j + 1]) {
                    // Swap elements
                    int temporary = array[j];
                    array[j] = array[j + 1];
                    array[j + 1] = temporary;
                }
            }
        }
    }

    public static void main(String[] args) {
        int[] numbers = {64, 34, 25, 12, 22, 11, 90};
        sortArray(numbers);
        System.out.println("Sorted array:");
        for (int value : numbers) {
            System.out.print(value + " ");
        }
    }
}`;

    code1Input.value = sample1;
    code2Input.value = sample2;
    fileName1Input.value = 'John Doe';
    fileName2Input.value = 'Jane Smith';
    updateLineCount(code1Input, lines1Span);
    updateLineCount(code2Input, lines2Span);

    // Show notification
    showNotification('Sample code loaded! Click "Analyze Similarity" to see results.', 'info');
}

/**
 * Analyze code similarity
 */
async function analyzeCode() {
    const code1 = code1Input.value.trim();
    const code2 = code2Input.value.trim();
    const fileName1 = fileName1Input.value.trim() || 'Student 1';
    const fileName2 = fileName2Input.value.trim() || 'Student 2';

    // Validation
    if (!code1 || !code2) {
        showNotification('Please paste both code submissions!', 'error');
        return;
    }

    // Show loading
    loadingIndicator.style.display = 'block';
    resultsSection.style.display = 'none';
    compareBtn.disabled = true;

    try {
        // Send request to backend
        const response = await fetch(API_URL, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify({
                code1: code1,
                code2: code2,
                fileName1: fileName1,
                fileName2: fileName2
            })
        });

        if (!response.ok) {
            throw new Error(`Server error: ${response.status}`);
        }

        const result = await response.json();

        // Display results
        displayResults(result, code1, code2, fileName1, fileName2);

        // Show notification
        showNotification('Analysis complete!', 'success');

    } catch (error) {
        console.error('Error:', error);
        showNotification(`Error: ${error.message}. Make sure the Java server is running!`, 'error');
    } finally {
        loadingIndicator.style.display = 'none';
        compareBtn.disabled = false;
    }
}

/**
 * Display analysis results
 */
function displayResults(result, code1, code2, fileName1, fileName2) {
    // Show results section
    resultsSection.style.display = 'block';

    // Scroll to results
    setTimeout(() => {
        resultsSection.scrollIntoView({ behavior: 'smooth', block: 'start' });
    }, 100);

    // Update verdict badge
    const verdictBadge = document.getElementById('verdictBadge');
    const verdictText = document.getElementById('verdictText');
    verdictText.textContent = result.verdict;
    verdictBadge.style.background = result.color;

    // Update overall percentage
    document.getElementById('overallPercentage').textContent = result.overallSimilarity.toFixed(1) + '%';

    // Update metrics
    document.getElementById('lineSimilarity').textContent = result.lineSimilarity.toFixed(1) + '%';
    document.getElementById('tokenSimilarity').textContent = result.tokenSimilarity.toFixed(1) + '%';
    document.getElementById('structuralSimilarity').textContent = result.structuralSimilarity.toFixed(1) + '%';
    document.getElementById('matchingLines').textContent = result.statistics.matchingLines;

    // Update chart
    updateChart(result);

    // Update side-by-side comparison
    updateComparison(code1, code2, fileName1, fileName2, result.matches);

    // Update matches list
    updateMatchesList(result.matches);
}

/**
 * Update similarity chart
 */
function updateChart(result) {
    const ctx = document.getElementById('similarityChart').getContext('2d');

    // Destroy previous chart if exists
    if (similarityChart) {
        similarityChart.destroy();
    }

    similarityChart = new Chart(ctx, {
        type: 'doughnut',
        data: {
            labels: ['Line Similarity', 'Token Similarity', 'Structural Similarity', 'Difference'],
            datasets: [{
                data: [
                    result.lineSimilarity,
                    result.tokenSimilarity,
                    result.structuralSimilarity,
                    Math.max(0, 100 - result.overallSimilarity)
                ],
                backgroundColor: [
                    '#4fc3f7',
                    '#81c784',
                    '#ffb74d',
                    '#e0e0e0'
                ],
                borderWidth: 2,
                borderColor: '#fff'
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: true,
            plugins: {
                legend: {
                    position: 'bottom',
                    labels: {
                        padding: 20,
                        font: {
                            size: 14,
                            weight: '600'
                        }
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
}

/**
 * Update side-by-side comparison with highlights
 */
function updateComparison(code1, code2, fileName1, fileName2, matches) {
    const lines1 = code1.split('\n');
    const lines2 = code2.split('\n');

    // Create sets of matching line numbers
    const matchedLines1 = new Set();
    const matchedLines2 = new Set();

    matches.forEach(match => {
        matchedLines1.add(match.file1Line);
        matchedLines2.add(match.file2Line);
    });

    // Update file names
    document.getElementById('compFileName1').textContent = fileName1;
    document.getElementById('compFileName2').textContent = fileName2;

    // Generate HTML for both files
    const comparison1 = document.getElementById('comparison1');
    const comparison2 = document.getElementById('comparison2');

    comparison1.innerHTML = generateComparisonHTML(lines1, matchedLines1);
    comparison2.innerHTML = generateComparisonHTML(lines2, matchedLines2);
}

/**
 * Generate HTML for comparison view
 */
function generateComparisonHTML(lines, matchedLines) {
    return lines.map((line, index) => {
        const lineNumber = index + 1;
        const isMatched = matchedLines.has(index);
        const lineClass = isMatched ? 'line matched' : 'line';

        // Escape HTML
        const escapedLine = escapeHtml(line);

        return `<span class="${lineClass}"><span class="line-number">${lineNumber}</span>${escapedLine || ' '}</span>`;
    }).join('\n');
}

/**
 * Update matches list
 */
function updateMatchesList(matches) {
    const matchesList = document.getElementById('matchesList');

    if (matches.length === 0) {
        matchesList.innerHTML = '<p style="text-align: center; color: #6c757d; padding: 40px;">No matching lines found.</p>';
        return;
    }

    matchesList.innerHTML = matches.map((match, index) => {
        const confidenceClass = match.confidence >= 0.9 ? 'match-confidence' : 'match-confidence';
        const confidenceColor = match.confidence >= 0.9 ? '#28a745' : '#ffc107';

        return `
            <div class="match-item">
                <div class="match-header">
                    <span class="match-lines">
                        <i class="fas fa-link"></i>
                        Line ${match.file1Line + 1} ↔ Line ${match.file2Line + 1}
                    </span>
                    <span class="${confidenceClass}" style="background: ${confidenceColor}">
                        ${(match.confidence * 100).toFixed(0)}% Match
                    </span>
                </div>
                <div class="match-content">${escapeHtml(match.content)}</div>
            </div>
        `;
    }).join('');
}

/**
 * Show notification
 */
function showNotification(message, type) {
    // Simple alert for now - can be enhanced with toast notifications
    const icon = type === 'success' ? '✓' : type === 'error' ? '✗' : 'ℹ';
    alert(`${icon} ${message}`);
}

/**
 * Escape HTML to prevent XSS
 */
function escapeHtml(text) {
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}

// ===== Keyboard Shortcuts =====
document.addEventListener('keydown', (e) => {
    // Ctrl/Cmd + Enter to analyze
    if ((e.ctrlKey || e.metaKey) && e.key === 'Enter') {
        e.preventDefault();
        analyzeCode();
    }

    // Ctrl/Cmd + K to clear
    if ((e.ctrlKey || e.metaKey) && e.key === 'k') {
        e.preventDefault();
        clearAll();
    }
});

// ===== Initial Message =====
console.log('%c Code Plagiarism Detector ', 'background: #2c3e50; color: white; font-size: 20px; padding: 10px;');
console.log('%c Built with Java OOP + HTML/CSS/JS ', 'background: #3498db; color: white; font-size: 14px; padding: 5px;');
console.log('Shortcuts: Ctrl+Enter to analyze, Ctrl+K to clear');
