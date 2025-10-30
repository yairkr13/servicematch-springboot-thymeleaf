# 🔧 ServiceMatch – Web Project

This is a full-stack web application built with Spring Boot, Thymeleaf, and MySQL, designed to connect people who need services with qualified service providers. The platform supports three types of users: seekers, providers, and administrators. Each user has their own personalized experience based on their role in the system.

The goal of this project is to create a reliable marketplace where people can easily find and hire service providers for various tasks - while giving service providers a platform to showcase their skills and grow their business.

**📄 Link to the full explanation and project record:**      
[Google Drive – Record](https://drive.google.com/file/d/1uM5dmvmjkbQdVc3dcxVtkxH1aCFAsT7z/view?usp=sharing)

---

## 🔧 How the Application Works

The system is divided into three main parts: seekers, providers, and shared functionality (guest access).

### 👥 User Accounts

- New users can register as either a seeker or a provider.
- Login is protected using Spring Security.
- Seekers can upgrade to Pro status for enhanced features.

---

### 🔍 Seeker Workflow

- Seekers can browse all available service categories and create service requests.
- They can post detailed service requests with descriptions, desired dates, and category selection.
- Seekers receive proposals from providers and can accept or reject them.
- The system tracks request status (OPEN, IN_PROGRESS, COMPLETED, CANCELLED).
- When a service is completed, seekers can rate and review the provider.
- Seekers have access to a personal dashboard showing their request history and status.

---

### 🛠️ Provider Workflow

- Providers have access to a personal dashboard that displays key statistics, such as total earnings and ratings.
- Providers can browse open service requests and submit proposals with pricing and messages.
- They can manage their proposals:
    - Submit competitive bids with detailed messages
    - Track proposal status (PENDING, ACCEPTED, REJECTED)
    - View their accepted jobs and completed work
- When a proposal is accepted, providers receive notifications and can begin work.
- Providers build their reputation through ratings and reviews from completed services.

---

### 👑 Admin Features

- Administrators can manage users, including banning/unbanning accounts.
- Category management for organizing service types.
- System monitoring and user activity oversight.
- Leaderboard management for top-rated providers.

---

## 🗂️ Initial Data (Seed Data)

To make it easier to test and explore the application, the project includes an initial SQL data file named:

`ex4.sql`

This file is located inside the project repository (in the root folder). To see the full functionality of the site, you can import the provided initial data file (`ex4.sql`) into your MySQL database using phpMyAdmin.

### 🧾 What's Included in the Data

- Seven default users with different roles
- Various service categories (Home Repair, Tutoring, Cleaning, etc.)
- Example service requests with different statuses
- Sample proposals and ratings

### 👤 Default User Accounts

**Admin Account:**
- Email: admin@servicematch.com (or username: admin)
- Password: admin123

**Regular Users (all with password: password123):**
- john.seeker@email.com (or username: seeker)
- sarah.client@email.com
- mike.buyer@email.com
- alice.dev@email.com (or username: provider)
- bob.designer@email.com
- emma.writer@email.com

---

### 🔑 AI Configuration
🛑 **This section is very important if you want PRO features to work properly!** 🛑


Please note - in order to enable the "Generate Description with AI" button, you need to have an API key for Gemini, which you will need to set as an environment variable for the project. The environment variable should be called GEMINI_API_KEY.

This is done as a security measure to not expose the key in the code itself.

## 💎 Pro Features

In this version, only Seekers have the option to "upgrade" and become Pro users.

Currently, the Pro upgrade provides two main benefits:

- **Unlimited Service Requests**: Ability to submit more than 2 service requests.
- **AI-Powered Request Completion (Carefully review the AI ​​Configuration above)**: Access to AI-powered request completion using Gemini integration, which helps generate and refine the service request details automatically.

---

## ⚠️ Known Limitations

In this project, each user account is assigned a single role - either **seeker** or **provider** - based on the selection during registration.

- If you want to act as both a seeker and a provider, you will need to register twice using two different email addresses - once for each role.
- The admin role is assigned manually through database updates.

| Name               | Email                                                 | ID        |
| ------------------ | ----------------------------------------------------- | --------- |
| **Omer Shimoni**   | [omershi@edu.jmc.ac.il](mailto:omershi@edu.jmc.ac.il) | 318201597 |
| **Yair Krothamer** | [yairkr@edu.jmc.ac.il](mailto:yairkr@edu.jmc.ac.il)   | 319010195 |
