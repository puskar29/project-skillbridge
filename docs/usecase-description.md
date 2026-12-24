# SkillBridge — Use Case Diagram

![SkillBridge Use Case Diagram](usecase-diagram.png)

Source: [`usecase-diagram.puml`](usecase-diagram.puml) (PlantUML) · Vector: [`usecase-diagram.svg`](usecase-diagram.svg)

## Actors

| Actor | Role in the system | Main responsibility |
|---|---|---|
| **Student** | `ROLE_STUDENT` | Finds opportunities, applies for internships, registers for workshops, and manages their profile/resume. |
| **Organizer** | `ROLE_ORGANIZER` | Creates and manages internships/workshops and reviews applications/registrations. Must be approved by the Super Admin first. |
| **Super Admin** | `ROLE_ADMIN` | Oversees the platform, approves/rejects organizer accounts, and monitors platform statistics and student accounts. |

## Use Cases by Actor

### Student
| Use case | Description |
|---|---|
| Register as Student | Create a student account with academic details and skills. |
| Log In / Log Out | Authenticate and end the session. |
| Browse / Search Opportunities | View and filter active internships and workshops. |
| View Opportunity Details | Open an internship/workshop to see its details. |
| Apply for Internship | Submit an application for an active internship. |
| Register for Workshop | Register for an active workshop. |
| View Student Dashboard | See applied internships and registered workshops. |
| Track Application / Registration Status | View the current status (pending, accepted, rejected). |
| View / Edit Profile | View and update personal, academic, and skill information. |
| Upload Profile Photo | Upload/change the profile picture. |
| Upload Resume | Upload a PDF resume. |

### Organizer
| Use case | Description |
|---|---|
| Register as Organizer | Create an organizer account with organization details. |
| Log In / Log Out | Authenticate and end the session. |
| View Organizer Dashboard | See organization statistics, applications, and registrations. |
| View / Edit Organizer Profile | View and update organization and contact information. |
| Upload Organizer Photo | Upload/change the organization/profile picture. |
| Create Internship | Publish a new internship (only after approval). |
| Update / Delete Internship | Edit or remove an owned internship. |
| Create Workshop | Publish a new workshop (only after approval). |
| Update / Delete Workshop | Edit or remove an owned workshop. |
| Review Internship Applications | View applications submitted to the organizer's internships. |
| Update Application Status | Accept or reject an application. |
| Review Workshop Registrations | View registrations for the organizer's workshops. |
| Update Registration Status | Accept or reject a registration. |

### Super Admin
| Use case | Description |
|---|---|
| Log In / Log Out | Authenticate and end the session. |
| View Admin Dashboard | See platform-wide counts and recent activity. |
| Monitor Platform Statistics | View totals for students, internships, workshops, applications, and registrations. |
| Manage Organizer Accounts | View all organizer accounts. |
| Approve Organizer | Approve an organizer so they can publish opportunities. |
| Reject / Disable Organizer | Reject or disable an organizer account. |
| View Student Accounts | View all registered student accounts. |

## Key Relationships

- **Register as Student** and **Register as Organizer** are specializations of **Register Account**.
- **View Student Dashboard** includes **Track Application / Registration Status**.
- **Update Application Status** includes **Review Internship Applications**.
- **Update Registration Status** includes **Review Workshop Registrations**.
- **Approve Organizer** and **Reject / Disable Organizer** include **Manage Organizer Accounts**.
- **View Admin Dashboard** includes **Monitor Platform Statistics**.
- All dashboard, profile, and action use cases require the actor to be logged in.
- An **Organizer must be approved by the Super Admin** before creating internships or workshops.
