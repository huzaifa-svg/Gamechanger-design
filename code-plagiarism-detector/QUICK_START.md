# 🚀 Quick Start Guide

## Running the Code Plagiarism Detector

### Step 1: Start the Server

```bash
cd backend
./run.sh
```

You should see:
```
============================================================
Code Plagiarism Detector Server Started
============================================================
Server running at: http://localhost:8080
API Endpoint: http://localhost:8080/api/compare
Press Ctrl+C to stop the server
============================================================
```

### Step 2: Open the Application

Open your web browser and navigate to:
```
http://localhost:8080
```

### Step 3: Test It Out!

**Option A: Load Sample Code**
1. Click the **"Load Sample"** button
2. This loads two similar bubble sort implementations
3. Click **"Analyze Similarity"**
4. See the results!

**Option B: Paste Your Own Code**
1. Paste code in the left text area (Student 1)
2. Paste code in the right text area (Student 2)
3. Optionally, change the student names
4. Click **"Analyze Similarity"**

---

## What You'll See

### 1. Overall Similarity Percentage
- Large percentage showing how similar the codes are
- Color-coded verdict badge (Red = High plagiarism, Green = Low similarity)

### 2. Detailed Metrics
- **Line Similarity**: Direct line matching
- **Token Similarity**: Code token analysis
- **Structural Similarity**: Code pattern matching
- **Matching Lines**: Number of identical/similar lines

### 3. Visual Chart
- Pie chart breaking down similarity types
- Interactive hover to see percentages

### 4. Side-by-Side Comparison
- Both codes displayed side-by-side
- **Yellow highlighted lines** = Matching code
- Line numbers for easy reference

### 5. Detailed Matches List
- Every matching line detailed
- Shows which line matches which
- Confidence percentage for each match

---

## Keyboard Shortcuts

- **Ctrl + Enter**: Analyze code
- **Ctrl + K**: Clear all

---

## For Your Expo Demo

### Perfect Demo Flow (3 minutes):

**Minute 1: Introduction**
- "This is a Code Plagiarism Detector built with Java OOP and web technologies"
- Show the clean, professional interface
- Explain: "Teachers can paste two student submissions and detect copying"

**Minute 2: Live Demo**
1. Click "Load Sample"
2. Point out: "These are two similar bubble sort implementations"
3. Click "Analyze Similarity"
4. **Highlight the results**:
   - "85% similarity - flagged as HIGH suspicion"
   - Show the pie chart
   - Scroll to highlighted comparison: "See the yellow highlights? These are matching lines"
   - Show the detailed matches list

**Minute 3: Technical Explanation**
- "Backend uses 4 OOP classes: CodeFile, SimilarityEngine, CodeComparator, ReportGenerator"
- "Three different algorithms: Line matching, Token analysis, Structural comparison"
- "Frontend communicates via REST API"
- "Real-time analysis with unlimited code length support"

**Closing**:
> "Perfect for CS teachers to maintain academic integrity. Fast, accurate, and easy to use!"

---

## Stopping the Server

Press **Ctrl + C** in the terminal where the server is running.

---

## Troubleshooting

### Server won't start?
```bash
# Make sure you're in the backend directory
cd backend

# Check if already compiled
ls *.class

# If no classes, compile first
./compile.sh

# Then run
./run.sh
```

### Can't access http://localhost:8080?
- Make sure the server is running (check the terminal)
- Try http://127.0.0.1:8080 instead
- Check if port 8080 is available

### Frontend shows error?
- Open browser console (F12)
- Check if server is running
- Verify the API endpoint in app.js matches server address

---

## Testing Different Code

Try these scenarios:

1. **Identical Code**: Copy-paste the same code twice → Should show ~100%
2. **Renamed Variables**: Same logic, different names → Should still detect (80-90%)
3. **Completely Different**: Different algorithms → Should show low similarity (0-20%)
4. **Partial Copy**: Some sections copied → Shows moderate similarity (40-60%)

---

## Project Structure at a Glance

```
code-plagiarism-detector/
├── backend/           → Java server and logic
│   ├── *.java        → OOP classes
│   ├── *.class       → Compiled classes
│   ├── lib/          → JSON library
│   ├── compile.sh    → Build script
│   └── run.sh        → Run script
├── frontend/         → Web interface
│   ├── index.html    → Structure
│   ├── style.css     → Beautiful design
│   └── app.js        → Interactivity
└── README.md         → Full documentation
```

---

**🎉 You're all set! Enjoy detecting plagiarism!**
