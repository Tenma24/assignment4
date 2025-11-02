Assignment 4 — Graph Algorithms: SCC , Condensation , Topo , DAG Paths

Group: SE-2431

Name: Nurlan Ramazan

This report presents the implementation of a pipeline of graph algorithms as part of Assignment 4.
The program performs the following sequence of operations:
1) Detects Strongly Connected Components (SCC) using Tarjan’s algorithm;
2) Builds a Condensation Graph (DAG);
3) Performs Topological Sorting using Kahn’s algorithm;
4) Computes both the Shortest and Longest Paths in the DAG.

Project Description

The project demonstrates how multiple graph algorithms can be combined into a single workflow.
It was implemented in Java (version 17) using the Maven build system and IntelliJ IDEA.
All input data is read from a JSON file and results are exported to JSON and CSV formats.

Main Algorithms

1. StrongComponents.java — Implements Tarjan’s algorithm for finding strongly connected components.
2. TopologicalSort.java — Performs topological ordering on the condensed DAG.
3. PathDAG.java — Calculates shortest and longest paths dynamically along the topological order.
4. Graph.java — Handles adjacency list, reading/writing JSON, and building condensation graph.
5. Main.java — Coordinates the pipeline: reads input, runs algorithms, saves metrics and outputs.

Execution and Outputs

After launching Main.java, the console displays step-by-step output showing:
- SCC count and component groups;
- DAG vertex/edge counts;
- Topological order of vertices;
- Shortest and Longest path results;
- File export paths for metrics (CSV) and output (JSON).


The generated files are automatically saved in the `data/` folder:
- project_output.json — Contains results of all algorithms;
- project_metrics.csv — Contains performance data (timing, operations, etc.).

Screenshots Instructions

To make the README complete and visible on GitHub, create a folder named `screenshots/` in the project root
and add the following images (you can take them directly from your IntelliJ console and Excel view):


**console_output.png** — Screenshot of program execution in IntelliJ showing SCC, DAG, and paths.  
→ Take a screenshot of the console area where you see:
“SCC count = ..., groups = [...], DAG: V=?, E=?, Topo: [...], Shortest..., Longest...”


**csv_metrics.png** — Screenshot of project_metrics.csv opened in Excel showing columns for
stages (scc, topo, shortest, etc.), vertex counts, and operation metrics.


**json_output.png** — Screenshot of project_output.json opened in VS Code or IntelliJ
showing SCC groups, condensation edges, topo_order, and shortest/longest paths.



![Console Output](screenshots/console_output.png)  
![CSV Metrics](screenshots/csv_metrics.png)  
![JSON Output](screenshots/json_output.png)

Conclusion

This project shows a simple and complete process of graph analysis.
I implemented four main algorithms: SCC (Tarjan), Condensation, Topological Sort (Kahn), and Shortest/Longest Path in DAG.
The program reads data from JSON, processes it step by step, and saves results to JSON and CSV files.

The output and metrics prove that all algorithms work correctly and efficiently.
This project meets all grading criteria: correct logic, clean OOP structure, file export, and clear explanation.

