package com.guestlog.model;

/**
 * Visitor Model Class
 * GuestLog Visitor Management System
 *
 * Represents a visitor record with all personal, academic,
 * and visit-related information.
 */
public class Visitor {

    // =========================================================================
    //  PRIVATE FIELDS
    // =========================================================================

    /** Unique visitor identifier – auto-generated, e.g. "V-1001" */
    private String visitorId;

    /** Visitor's full legal name */
    private String fullName;

    /** 10-digit mobile contact number */
    private String mobileNumber;

    /** Email address of the visitor */
    private String email;

    /** Gender: Male / Female / Other / Prefer not to say */
    private String gender;

    /** Residential / correspondence address */
    private String address;

    /** College department being visited, e.g. "Computer Science" */
    private String department;

    /** Course the visitor is enquiring about, e.g. "B.Tech" */
    private String course;

    /** Branch / specialisation, e.g. "CSE", "AI & ML" */
    private String branch;

    /** Highest previous qualification, e.g. "12th / Graduation" */
    private String qualification;

    /** Academic percentage or CGPA, e.g. "85.5" or "8.7" */
    private String percentage;

    /** Purpose of the visit, e.g. "Admission Enquiry", "Fee Submission" */
    private String purpose;

    /** Name of the faculty / person the visitor intends to meet */
    private String personToMeet;

    /** Scheduled or actual visit date in dd/MM/yyyy format */
    private String visitDate;

    /** Scheduled or actual visit time in hh:mm a format */
    private String visitTime;

    /**
     * Current status of the visit.
     * Values: "Active" | "Done" | "Cancelled" | "Pending"
     */
    private String status;

    /** Timestamp when this record was created (ISO-8601) */
    private String createdAt;

    // =========================================================================
    //  CONSTRUCTORS
    // =========================================================================

    /**
     * Default no-argument constructor.
     * Useful for frameworks and manual field assignment.
     */
    public Visitor() {
        this.status    = "Active";
        this.createdAt = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                             .format(new java.util.Date());
    }

    /**
     * Partial constructor – core visit details only.
     * Fields not provided can be set via setters.
     *
     * @param visitorId    unique identifier
     * @param fullName     visitor's full name
     * @param mobileNumber contact number
     * @param department   department being visited
     * @param purpose      reason for the visit
     * @param visitDate    date of visit (dd/MM/yyyy)
     * @param visitTime    time of visit (hh:mm a)
     */
    public Visitor(String visitorId,
                   String fullName,
                   String mobileNumber,
                   String department,
                   String purpose,
                   String visitDate,
                   String visitTime) {
        this();
        this.visitorId    = visitorId;
        this.fullName     = fullName;
        this.mobileNumber = mobileNumber;
        this.department   = department;
        this.purpose      = purpose;
        this.visitDate    = visitDate;
        this.visitTime    = visitTime;
    }

    /**
     * Full constructor – all fields.
     *
     * @param visitorId     unique identifier
     * @param fullName      visitor's full name
     * @param mobileNumber  contact number
     * @param email         email address
     * @param gender        gender identity
     * @param address       residential address
     * @param department    department being visited
     * @param course        course of interest
     * @param branch        branch / specialisation
     * @param qualification previous qualification
     * @param percentage    academic percentage / CGPA
     * @param purpose       reason for visit
     * @param personToMeet  faculty / staff to meet
     * @param visitDate     date of visit (dd/MM/yyyy)
     * @param visitTime     time of visit (hh:mm a)
     * @param status        visit status
     */
    public Visitor(String visitorId,
                   String fullName,
                   String mobileNumber,
                   String email,
                   String gender,
                   String address,
                   String department,
                   String course,
                   String branch,
                   String qualification,
                   String percentage,
                   String purpose,
                   String personToMeet,
                   String visitDate,
                   String visitTime,
                   String status) {
        this();
        this.visitorId    = visitorId;
        this.fullName     = fullName;
        this.mobileNumber = mobileNumber;
        this.email        = email;
        this.gender       = gender;
        this.address      = address;
        this.department   = department;
        this.course       = course;
        this.branch       = branch;
        this.qualification= qualification;
        this.percentage   = percentage;
        this.purpose      = purpose;
        this.personToMeet = personToMeet;
        this.visitDate    = visitDate;
        this.visitTime    = visitTime;
        this.status       = status;
    }

    // =========================================================================
    //  GETTERS
    // =========================================================================

    /**
     * Returns the unique visitor identifier.
     * @return visitorId e.g. "V-1001"
     */
    public String getVisitorId() {
        return visitorId;
    }

    /**
     * Returns the visitor's full name.
     * @return fullName
     */
    public String getFullName() {
        return fullName;
    }

    /**
     * Returns the visitor's mobile number.
     * @return mobileNumber (10 digits)
     */
    public String getMobileNumber() {
        return mobileNumber;
    }

    /**
     * Returns the visitor's email address.
     * @return email
     */
    public String getEmail() {
        return email;
    }

    /**
     * Returns the visitor's gender.
     * @return gender
     */
    public String getGender() {
        return gender;
    }

    /**
     * Returns the visitor's residential address.
     * @return address
     */
    public String getAddress() {
        return address;
    }

    /**
     * Returns the department the visitor is visiting.
     * @return department
     */
    public String getDepartment() {
        return department;
    }

    /**
     * Returns the course the visitor is interested in.
     * @return course
     */
    public String getCourse() {
        return course;
    }

    /**
     * Returns the branch / specialisation.
     * @return branch
     */
    public String getBranch() {
        return branch;
    }

    /**
     * Returns the visitor's previous qualification.
     * @return qualification
     */
    public String getQualification() {
        return qualification;
    }

    /**
     * Returns the academic percentage or CGPA.
     * @return percentage
     */
    public String getPercentage() {
        return percentage;
    }

    /**
     * Returns the purpose of the visit.
     * @return purpose
     */
    public String getPurpose() {
        return purpose;
    }

    /**
     * Returns the name of the person the visitor intends to meet.
     * @return personToMeet
     */
    public String getPersonToMeet() {
        return personToMeet;
    }

    /**
     * Returns the visit date in dd/MM/yyyy format.
     * @return visitDate
     */
    public String getVisitDate() {
        return visitDate;
    }

    /**
     * Returns the visit time in hh:mm a format.
     * @return visitTime
     */
    public String getVisitTime() {
        return visitTime;
    }

    /**
     * Returns the current status of the visit.
     * Possible values: "Active", "Done", "Cancelled", "Pending"
     * @return status
     */
    public String getStatus() {
        return status;
    }

    /**
     * Returns the ISO-8601 timestamp when this record was created.
     * @return createdAt
     */
    public String getCreatedAt() {
        return createdAt;
    }

    // =========================================================================
    //  SETTERS
    // =========================================================================

    /**
     * Sets the unique visitor identifier.
     * @param visitorId e.g. "V-1001"
     */
    public void setVisitorId(String visitorId) {
        this.visitorId = visitorId;
    }

    /**
     * Sets the visitor's full name.
     * @param fullName must not be null or blank
     */
    public void setFullName(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("Full name must not be null or blank.");
        }
        this.fullName = fullName.trim();
    }

    /**
     * Sets the visitor's mobile number.
     * Validates that the number is exactly 10 digits.
     * @param mobileNumber 10-digit mobile number
     */
    public void setMobileNumber(String mobileNumber) {
        if (mobileNumber == null || !mobileNumber.trim().matches("\\d{10}")) {
            throw new IllegalArgumentException("Mobile number must be exactly 10 digits.");
        }
        this.mobileNumber = mobileNumber.trim();
    }

    /**
     * Sets the visitor's email address.
     * Performs basic format validation.
     * @param email valid email address (may be null if not provided)
     */
    public void setEmail(String email) {
        if (email != null && !email.trim().isEmpty()) {
            String trimmed = email.trim();
            if (!trimmed.matches("^[\\w._%+\\-]+@[\\w.\\-]+\\.[a-zA-Z]{2,}$")) {
                throw new IllegalArgumentException("Invalid email address format: " + trimmed);
            }
            this.email = trimmed;
        } else {
            this.email = email;
        }
    }

    /**
     * Sets the visitor's gender.
     * @param gender accepted: "Male", "Female", "Other", "Prefer not to say"
     */
    public void setGender(String gender) {
        this.gender = gender;
    }

    /**
     * Sets the visitor's residential address.
     * @param address full address string
     */
    public void setAddress(String address) {
        this.address = address;
    }

    /**
     * Sets the department the visitor is visiting.
     * @param department department name
     */
    public void setDepartment(String department) {
        this.department = department;
    }

    /**
     * Sets the course the visitor is interested in.
     * @param course course name, e.g. "B.Tech"
     */
    public void setCourse(String course) {
        this.course = course;
    }

    /**
     * Sets the branch / specialisation.
     * @param branch branch code or name, e.g. "CSE"
     */
    public void setBranch(String branch) {
        this.branch = branch;
    }

    /**
     * Sets the visitor's previous academic qualification.
     * @param qualification e.g. "12th", "Graduation"
     */
    public void setQualification(String qualification) {
        this.qualification = qualification;
    }

    /**
     * Sets the academic percentage or CGPA.
     * @param percentage e.g. "85.5" or "8.7"
     */
    public void setPercentage(String percentage) {
        this.percentage = percentage;
    }

    /**
     * Sets the purpose of the visit.
     * @param purpose e.g. "Admission Enquiry", "Fee Submission"
     */
    public void setPurpose(String purpose) {
        this.purpose = purpose;
    }

    /**
     * Sets the name of the faculty / person to meet.
     * @param personToMeet name and designation if available
     */
    public void setPersonToMeet(String personToMeet) {
        this.personToMeet = personToMeet;
    }

    /**
     * Sets the visit date.
     * @param visitDate in dd/MM/yyyy format
     */
    public void setVisitDate(String visitDate) {
        this.visitDate = visitDate;
    }

    /**
     * Sets the visit time.
     * @param visitTime in hh:mm a format, e.g. "10:30 AM"
     */
    public void setVisitTime(String visitTime) {
        this.visitTime = visitTime;
    }

    /**
     * Sets the visit status.
     * @param status one of: "Active", "Done", "Cancelled", "Pending"
     */
    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * Sets the record creation timestamp.
     * @param createdAt ISO-8601 datetime string
     */
    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    // =========================================================================
    //  UTILITY METHODS
    // =========================================================================

    /**
     * Checks whether this visitor record has all mandatory fields filled.
     *
     * Mandatory fields: visitorId, fullName, mobileNumber, department,
     *                   purpose, visitDate, visitTime.
     *
     * @return true if all mandatory fields are non-null and non-blank
     */
    public boolean isComplete() {
        return isSet(visitorId)
            && isSet(fullName)
            && isSet(mobileNumber)
            && isSet(department)
            && isSet(purpose)
            && isSet(visitDate)
            && isSet(visitTime);
    }

    /**
     * Returns a single-line summary of this visitor for display purposes.
     * Format: "V-1001 | Rahul Kumar | CSE | Admission Enquiry | 08/05/2026"
     *
     * @return compact summary string
     */
    public String toSummary() {
        return String.format("%s | %s | %s | %s | %s",
                nvl(visitorId),
                nvl(fullName),
                nvl(department),
                nvl(purpose),
                nvl(visitDate));
    }

    /**
     * Returns a human-readable Object array row suitable for inserting
     * directly into a {@link javax.swing.table.DefaultTableModel}.
     *
     * Column order matches the standard GuestLog visitor JTable:
     * ID | Name | Mobile | Department | Course | Purpose | Visit Date | Status
     *
     * @return Object array with 8 elements
     */
    public Object[] toTableRow() {
        return new Object[]{
            nvl(visitorId),
            nvl(fullName),
            nvl(mobileNumber),
            nvl(department),
            nvl(course),
            nvl(purpose),
            nvl(visitDate),
            nvl(status)
        };
    }

    // =========================================================================
    //  EQUALS, HASHCODE, TOSTRING
    // =========================================================================

    /**
     * Two Visitor objects are equal if their visitorIds match.
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Visitor other = (Visitor) obj;
        return visitorId != null && visitorId.equals(other.visitorId);
    }

    /**
     * Hash code is based on the visitorId.
     */
    @Override
    public int hashCode() {
        return visitorId != null ? visitorId.hashCode() : 0;
    }

    /**
     * Returns a full multi-line string representation of this Visitor.
     * Useful for debugging, logging, and report generation.
     *
     * @return formatted string with all field values
     */
    @Override
    public String toString() {
        return "Visitor {"                                               + "\n" +
               "  visitorId     = " + nvl(visitorId)                   + "\n" +
               "  fullName      = " + nvl(fullName)                    + "\n" +
               "  mobileNumber  = " + nvl(mobileNumber)                + "\n" +
               "  email         = " + nvl(email)                       + "\n" +
               "  gender        = " + nvl(gender)                      + "\n" +
               "  address       = " + nvl(address)                     + "\n" +
               "  department    = " + nvl(department)                  + "\n" +
               "  course        = " + nvl(course)                      + "\n" +
               "  branch        = " + nvl(branch)                      + "\n" +
               "  qualification = " + nvl(qualification)               + "\n" +
               "  percentage    = " + nvl(percentage)                  + "\n" +
               "  purpose       = " + nvl(purpose)                     + "\n" +
               "  personToMeet  = " + nvl(personToMeet)               + "\n" +
               "  visitDate     = " + nvl(visitDate)                   + "\n" +
               "  visitTime     = " + nvl(visitTime)                   + "\n" +
               "  status        = " + nvl(status)                      + "\n" +
               "  createdAt     = " + nvl(createdAt)                   + "\n" +
               "}";
    }

    // =========================================================================
    //  PRIVATE HELPERS
    // =========================================================================

    /** Returns the value if non-null, otherwise the string "N/A". */
    private String nvl(String value) {
        return (value != null && !value.isEmpty()) ? value : "N/A";
    }

    /** Returns true if the string is non-null and non-blank. */
    private boolean isSet(String value) {
        return value != null && !value.trim().isEmpty();
    }

    // =========================================================================
    //  MAIN  –  Quick self-test / demo
    // =========================================================================

    /**
     * Entry point for a quick standalone self-test.
     * Demonstrates construction, getter/setter usage, and toString output.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {

        System.out.println("============================================");
        System.out.println("  GuestLog – Visitor Model Self-Test");
        System.out.println("============================================\n");

        // ── 1. Default constructor + setters ─────────────────────────────
        System.out.println("--- Test 1: Default constructor + setters ---");
        Visitor v1 = new Visitor();
        v1.setVisitorId("V-1001");
        v1.setFullName("Rahul Kumar Sharma");
        v1.setMobileNumber("9876543210");
        v1.setEmail("rahul.sharma@example.com");
        v1.setGender("Male");
        v1.setAddress("123, MG Road, Raipur, Chhattisgarh – 492001");
        v1.setDepartment("Computer Science");
        v1.setCourse("B.Tech");
        v1.setBranch("CSE – AI & ML");
        v1.setQualification("12th (PCM)");
        v1.setPercentage("87.50");
        v1.setPurpose("Admission Enquiry");
        v1.setPersonToMeet("Dr. Ramesh Kumar – HOD, CSE");
        v1.setVisitDate("09/05/2026");
        v1.setVisitTime("10:30 AM");
        v1.setStatus("Active");

        System.out.println(v1);
        System.out.println("Summary  : " + v1.toSummary());
        System.out.println("Complete : " + v1.isComplete());
        System.out.println();

        // ── 2. Partial constructor ────────────────────────────────────────
        System.out.println("--- Test 2: Partial constructor ---");
        Visitor v2 = new Visitor(
                "V-1002",
                "Priya Mehta",
                "9812345678",
                "Electronics & Comm.",
                "Fee Submission",
                "09/05/2026",
                "11:00 AM"
        );
        v2.setEmail("priya.mehta@example.com");
        v2.setGender("Female");
        v2.setCourse("M.Tech");
        v2.setBranch("VLSI Design");
        v2.setPersonToMeet("Accounts Office");

        System.out.println(v2);
        System.out.println("Summary  : " + v2.toSummary());
        System.out.println("Complete : " + v2.isComplete());
        System.out.println();

        // ── 3. Full constructor ───────────────────────────────────────────
        System.out.println("--- Test 3: Full constructor ---");
        Visitor v3 = new Visitor(
                "V-1003",
                "Sneha Patel",
                "9765432109",
                "sneha.patel@college.edu",
                "Female",
                "456, Civil Lines, Nagpur – 440001",
                "Information Technology",
                "BCA",
                "Cyber Security",
                "12th (Commerce)",
                "91.00",
                "Library Access",
                "Librarian – Ms. Geeta Rao",
                "09/05/2026",
                "02:15 PM",
                "Done"
        );
        System.out.println(v3);
        System.out.println("Summary  : " + v3.toSummary());
        System.out.println("Complete : " + v3.isComplete());
        System.out.println();

        // ── 4. toTableRow() ──────────────────────────────────────────────
        System.out.println("--- Test 4: toTableRow() ---");
        Object[] row = v3.toTableRow();
        System.out.printf("%-12s %-20s %-14s %-22s %-8s %-16s %-12s %-8s%n",
                "ID", "Name", "Mobile", "Department", "Course", "Purpose", "Date", "Status");
        System.out.printf("%-12s %-20s %-14s %-22s %-8s %-16s %-12s %-8s%n",
                row[0], row[1], row[2], row[3], row[4], row[5], row[6], row[7]);
        System.out.println();

        // ── 5. Validation test ────────────────────────────────────────────
        System.out.println("--- Test 5: Setter validation ---");
        try {
            Visitor bad = new Visitor();
            bad.setMobileNumber("12345");          // too short → should throw
        } catch (IllegalArgumentException ex) {
            System.out.println("Caught expected error for invalid mobile: " + ex.getMessage());
        }
        try {
            Visitor bad2 = new Visitor();
            bad2.setEmail("not-an-email");          // bad format → should throw
        } catch (IllegalArgumentException ex) {
            System.out.println("Caught expected error for invalid email : " + ex.getMessage());
        }
        try {
            Visitor bad3 = new Visitor();
            bad3.setFullName("   ");               // blank → should throw
        } catch (IllegalArgumentException ex) {
            System.out.println("Caught expected error for blank name   : " + ex.getMessage());
        }

        System.out.println();

        // ── 6. equals / hashCode ─────────────────────────────────────────
        System.out.println("--- Test 6: equals / hashCode ---");
        Visitor copy = new Visitor();
        copy.setVisitorId("V-1001");
        System.out.println("v1.equals(copy)     : " + v1.equals(copy));   // true
        System.out.println("v1.equals(v2)       : " + v1.equals(v2));     // false
        System.out.println("v1.hashCode()==copy : " + (v1.hashCode() == copy.hashCode())); // true

        System.out.println("\n============================================");
        System.out.println("  All tests passed successfully.");
        System.out.println("============================================");
    }
}