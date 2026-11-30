# NJSM Grocery Compare using Java, HTML, Spring Boot and MySQL

A Java website for comparing grocery prices in a ZIP code. Created by NJSM Co. (Team 2, Fall 2026).

# Requirements

1. JDK **17 or later** (can check with `java -version` in VS Code terminal)
2. Apache Maven **3.6.3 or later** (can check with `mvn -version` in VS Code terminal)
3. MySQL Server **8 or later**
4. VS Code with Java extension

# How to run

1. Download all requirements

2. Start a MySQL Server. Use `Win + R` and search for `services.msc`. Find `MySQL80` or `MySQL84` and click start.

3. MySQL will ask you to create a root password. **DO NOT FORGET THIS PASSWORD AS YOU WILL NOT BE ABLE TO RUN THE WEBSITE!!!**

4. Create the database by using the **MySQL Command Line Client** by entering: **(Remove the backtick)**
   `CREATE DATABSE IF NOT EXISTS njsm_grocery`
    `CHARACTER SET utf8mb4 COLLATE utf8mb4 COLLATE utf8mb4_unicode_ci;`
   You can verify if the database was created successfully by entering `SHOW DATABASES`

5. Open the project folder in VS Code and create a new terminal. Run the following commands: **(Remove the backtick)**
  `$env:DB_USER="root"`
  `$env:DB_PASSWORD=" **enter your MySQL password** "`
  `$env:SEED_DATA="true"`
  **SEED_DATA must be set to true during the first run. It should be set to false when running the website again**

6. In the terminal, create an Administrator account by running the following commands: **(Remove the backtick)**
  `$env:ADMIN_USERNAME="admin"`
  `$env:ADMIN_EMAIL=" **create a email** "`
  `$env:ADMIN_PASSWORD=" **create a password (must be 8 characters or longer)** "`

7. In the terminal, run the following commands: **(Remove the backtick)**
  `mvn clean package`
  `mvn spring-boot:run`

8. The website is now running. Open the website on a browser by visiting **http://localhost:8080**. If port 8080 is for some reason being used, you can open the project folder and go to **src -> main -> resources -> application.properties**. In **Line 2**, you can change the port to your choice and use it correspondingly for the link above.

9. You can now use the website and search for groceries in a ZIP code; the demo ZIP code is 21204. You can add ZIP codes, products, grocery stores if you are logged in as an Admin. (instructions are below)

10. Create an account using a username, email and password. The account will need to be verified by an Admin before you can use the report price and grocery list features. Once the account is verified, you can log back in and use the two features.

11. Log in as Admin to verify your account. You can approve or reject reported prices. You can add ZIP codes, stores, products and prices. You can manage products and prices.

12. Enjoy our website!
