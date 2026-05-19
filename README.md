# Welsh Blood Service Decision Aiding Tool

A full stack decision aiding system developed as a client project for the Welsh Blood Service during my second year of university. The application was designed to support hospital staff when making referrals to the Welsh Blood Service by guiding users through structured questionnaires and generating recommendations based on clinical decision paths.

The main goal of the system was to reduce the number of improper referrals being submitted to the WBS by standardising the referral process and ensuring staff reached the correct outcome before submitting a case.

## Overview

The system was built as a Spring Boot web application using a layered architecture with controllers, services, and repositories. The questionnaire itself was represented as a graph structure, allowing administrators to create flexible decision paths that could evolve over time without hardcoded workflows.

The application supported three main user groups:

- Hospital staff completing referrals
- Hospital administrators reviewing submissions
- Welsh Blood Service administrators managing questionnaire logic and hospitals

## Key features

### Dynamic questionnaire system

The referral flow was built around a graph based questionnaire engine. Questions could branch into different follow up questions depending on user answers, eventually leading to a recommendation or outcome.

The system included protection against invalid questionnaire structures by preventing loops from being introduced into the graph during question creation and editing.

### Special case management

Some outcomes could be reached through multiple unique routes in the questionnaire. The system included an algorithm for identifying these "special cases" and allowing WBS administrators to override the default recommendation depending on the exact route taken.

Rather than storing precomputed paths, the application recalculated routes dynamically from the questionnaire graph. This ensured recommendations stayed correct as the questionnaire evolved over time.

### Hospital management

WBS administrators could:

- Create, edit, and delete hospitals
- Manage hospital administrator accounts
- Reset passwords securely
- Automatically generate and email credentials

Passwords were generated server side, stored only in hashed form, and never exposed after creation.

### Submission review and PDF exports

Hospital administrators could review completed submissions for their own hospital using filtering and sorting tools.

The system could also generate PDF reports on demand using the latest questionnaire logic and recommendation rules. PDFs were not stored permanently, avoiding duplicated or outdated data.

## Technical highlights

- Spring Boot
- Spring MVC
- Spring Security
- Spring Data JPA
- Thymeleaf
- Mockito
- JUnit
- MockMvc

The project followed a service oriented architecture where controllers remained thin and business logic was isolated in services. Repository classes handled persistence separately from application logic, making the codebase easier to test and maintain.

Security decisions were handled server side throughout the system. For example, hospital administrators only had access to submissions belonging to their own hospital, determined from the authenticated session rather than browser supplied identifiers.

## Testing

The project included multiple levels of automated testing.

### Service tests

Mockito based unit tests were used to validate:

- Questionnaire graph traversal
- Special case detection
- Filtering and sorting logic
- Recommendation generation

### Repository tests

`@DataJpaTest` was used to validate repository behaviour and database queries independently.

### Full integration tests

`@SpringBootTest` and MockMvc were used for end to end testing of features such as:

- Hospital creation workflows
- Role based access control
- Secure PDF downloads
- Authentication protected routes

## Design decisions

A major design decision throughout the project was to recalculate derived data rather than store it.

Examples included:

- Rebuilding questionnaire routes dynamically instead of storing paths
- Generating PDFs on request instead of persisting reports

This reduced the risk of stale or inconsistent data as the questionnaire changed over time.

Another important focus was separation of concerns. Controllers only handled requests and responses, while services contained business rules and repositories handled persistence. This made features easier to test independently and simplified long term maintenance.

## What I worked on

My contributions focused primarily on:

- Special case eligibility algorithms
- Questionnaire graph traversal and validation
- Hospital management workflows
- Authentication and access control
- Submission filtering and reporting
- PDF generation
- Automated testing across multiple layers of the application

## Lessons learned

This project was my first experience working on a real client facing software system with evolving requirements and multiple user roles.

It gave me practical experience with:

- Enterprise application architecture
- Secure authentication and authorisation
- Service based design patterns
- Automated testing strategies
- Building maintainable business logic
- Working within a collaborative development team

It also reinforced the importance of designing systems that remain flexible as requirements change over time.