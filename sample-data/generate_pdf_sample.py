from reportlab.lib.pagesizes import LETTER
from reportlab.pdfgen import canvas
from reportlab.lib.units import inch

path = "/home/claude/ats-resume-analyzer/sample-data/sample-resume-alex-morgan.pdf"
c = canvas.Canvas(path, pagesize=LETTER)
width, height = LETTER
y = height - inch

def line(text, size=11, bold=False, gap=16):
    global y
    c.setFont("Helvetica-Bold" if bold else "Helvetica", size)
    c.drawString(inch, y, text)
    y -= gap

line("Alex Morgan", size=16, bold=True, gap=20)
line("Senior Software Engineer", size=12)
line("alex.morgan.dev@example.com | +1 (555) 019-2834 | Austin, TX", gap=26)

line("Summary", size=13, bold=True, gap=18)
line("Backend-focused software engineer with 4 years of experience building REST")
line("APIs and internal tools using Java and Spring Boot.", gap=26)

line("Skills", size=13, bold=True, gap=18)
line("Java, Spring Boot, Angular, SQL, REST APIs, Git, JavaScript, HTML, CSS", gap=26)

line("Experience", size=13, bold=True, gap=18)
line("Software Engineer - Northwind Retail Group (Jan 2022 - Present)", bold=True)
line("- Built and maintained REST APIs in Java and Spring Boot, reducing order")
line("  processing time by 18%.")
line("- Developed an Angular dashboard used by 40+ warehouse staff daily.")
line("- Wrote SQL queries against a PostgreSQL database for reporting features.", gap=26)

line("Junior Developer - Lakeview Software Co. (Jun 2020 - Dec 2021)", bold=True)
line("- Implemented REST API endpoints in Java for a support ticketing tool.")
line("- Fixed over 60 bugs across an 18-month period.", gap=26)

line("Education", size=13, bold=True, gap=18)
line("B.S. in Computer Science - University of Texas at Austin (2016 - 2020)", gap=26)

line("Projects", size=13, bold=True, gap=18)
line("Personal Budget Tracker - Java/Spring Boot + Angular expense tracking app.")

c.save()
print("Sample PDF resume written.")
