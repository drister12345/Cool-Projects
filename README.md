<img width="800" height="600" alt="Internship autosave" src="https://github.com/user-attachments/assets/f0ec7277-f8e5-4b43-8299-e882414a4c20" />

# Astral Anchor
A custom 3D stealth-puzzle engine built from scratch in Java.

## Overview
Astral Anchor is a vertical slice of a grid-based stealth game. Rather than using an off-the-shelf engine, this project focuses on core engine architecture, featuring a bespoke data-driven level parser, finite state machine AI, and dynamic distance-based rendering.

## Technical Architecture
* **Sensory AI (Finite State Machine):** Implemented autonomous enemy behavior using JOML vector mathematics and dot-product calculations to create a true field-of-view vision cone, overriding standard patrol routes with dynamic investigation pathing when triggered.
* **Data-Driven Level Parsing:** Decoupled game logic from level design by writing a custom file parser that reads ASCII text files and dynamically generates 3D geometry and entity placements at runtime.
* **Custom Rendering Pipeline:** Built a localized distance-attenuation lighting system to create atmospheric "fog of war" alongside pulsating emission effects for interactive terminal UI.

## Build Instructions
This project uses Gradle. To compile and run the engine locally:
1. Ensure Java 17+ is installed.
2. Clone this repository.
3. Open a terminal in the root directory.
4. Execute `.\gradlew run`
