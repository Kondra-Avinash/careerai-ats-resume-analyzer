"""Generates the sample resume (DOCX) and job description (TXT) used for
manual testing and demos. Uses fictional information only.
Run with: python3 generate_samples.py
"""
from docx import Document
from docx.shared import Pt

doc = Document()

def add_heading(text):
    h = doc.add_heading(text, level=1)
    return h

def add_line(text, bold=False):
    p = doc.add_paragraph()
    run = p.add_run(text)
    run.bold = bold
    return p

add_line("Alex Morgan", bold=True)
add_line("Senior Software Engineer")
add_line("alex.morgan.dev@example.com | +1 (555) 019-2834 | Austin, TX")

add_heading("Summary")
add_line(
    "Backend-focused software engineer with 4 years of experience building REST "
    "APIs and internal tools using Java and Spring Boot. Comfortable owning "
    "features end to end, from design through deployment."
)

add_heading("Skills")
add_line("Java, Spring Boot, Angular, SQL, REST APIs, Git, JavaScript, HTML, CSS")

add_heading("Experience")
add_line("Software Engineer - Northwind Retail Group (Jan 2022 - Present)", bold=True)
doc.add_paragraph(
    "Built and maintained REST APIs in Java and Spring Boot powering the "
    "internal order-management system, reducing average order-processing "
    "time by 18%.", style="List Bullet"
)
doc.add_paragraph(
    "Developed an Angular dashboard used by 40+ warehouse staff daily to "
    "track inventory discrepancies.", style="List Bullet"
)
doc.add_paragraph(
    "Wrote SQL queries and stored procedures against a PostgreSQL database "
    "to support new reporting features.", style="List Bullet"
)
doc.add_paragraph(
    "Collaborated with a team of 5 engineers using Git for version control "
    "and code review.", style="List Bullet"
)

add_line("Junior Developer - Lakeview Software Co. (Jun 2020 - Dec 2021)", bold=True)
doc.add_paragraph(
    "Implemented REST API endpoints in Java for a customer support ticketing "
    "tool.", style="List Bullet"
)
doc.add_paragraph(
    "Fixed over 60 bugs reported through the internal issue tracker across "
    "an 18-month period.", style="List Bullet"
)

add_heading("Education")
add_line("B.S. in Computer Science - University of Texas at Austin (2016 - 2020)")

add_heading("Projects")
add_line("Personal Budget Tracker - a Java/Spring Boot + Angular app for tracking monthly expenses, built and deployed independently.")

doc.save("/home/claude/ats-resume-analyzer/sample-data/sample-resume-alex-morgan.docx")
print("Sample resume written.")
