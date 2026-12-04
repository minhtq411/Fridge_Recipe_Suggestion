# Fridge Management Application

A practice project focus in desktop application built with Java (JDK 26), JavaFX and PostgreSQL (via JDBC) to manage stored food items, quantities, measurement units, and expiry dates.
Inspired by the idea that clients always forget to note the items that they bought, often forget the food's expiry date and their amount, affecting the food quality.
This project also imply AI to create a smart fridge, not only storing the ingredients but also store user's food recipe.
The fridge will automatically suggest the user what is the possible and best recipe to cook based on the ingredient and their: expiry date, amount and their availability in the fridge.

## Features
- Add new food categories (`Food`) and log fridge items (`FridgeItem`) with quantity, unit, and expiry date.
- Created great amount of tests cases to test the methods.
- View stored items in a `TableView` with automatic refresh after changes.
- Switch between **Add** and **Delete** modes to remove selected items from the fridge.
- Added a new way to remove (adjust) a dish partially by its amount.
- Integrated AI such that: Paste in a recipe (as text), and the AI will return the dish name and a structured list of ingredients, pre-filled into a recipe form to edit and save.

## Tech Stack
- **Language:** Java (JDK 26)
- **UI:** JavaFX
- **Database:** PostgreSQL with JDBC
- **Build Tool:** Maven

## Project Structure
- `fridge/` — Domain models (`Food`, `FridgeItem`, `FoodInformation`, `Unit`), database setup, configuration loader, and repositories (`FoodRepository`, `FridgeItemRepository`).
- `ui/` — JavaFX application (`FridgeApplication`) and UI layout/event handling.

# Acknowledgement
- Backends have been implemented mostly by me, from linking PostGreSQL to Java using JDBC to logic, and creating table's structure.
- Frontends have been implemented with the help of AI, with the logic provided mostly by me.

## Setup & Running
1. Ensure PostgreSQL is running and create a database for the application.
2. Configure your database connection settings (URL, username, password).
3. Build and run the project with Maven:
```bash
   mvn clean javafx:run
