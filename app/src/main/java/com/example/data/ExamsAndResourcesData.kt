package com.example.data

data class ExamInfo(
    val id: String,
    val name: String,
    val routeTags: List<String>,
    val timing: String,
    val whoIsItFor: String,
    val officialUrl: String,
    val highlights: String
)

data class ComparisonRow(
    val criterion: String,
    val puc: String,
    val diploma: String,
    val iti: String
)

data class ScholarshipInfo(
    val id: String,
    val name: String,
    val provider: String,
    val eligibility: String,
    val benefit: String,
    val officialUrl: String
)

data class LearningPlatform(
    val id: String,
    val name: String,
    val focus: String,
    val officialUrl: String
)

data class DocumentChecklistItem(
    val id: String,
    val title: String,
    val whyNeeded: String
)

data class CareerExplorerItem(
    val id: String,
    val title: String,
    val requiredCourse: String,
    val keySkills: List<String>,
    val growthPath: String
)

data class QuizQuestion(
    val id: Int,
    val question: String,
    val options: List<QuizOption>
)

data class QuizOption(
    val label: String,
    val pucScore: Int,
    val diplomaScore: Int,
    val itiScore: Int
)

object ExamsAndResourcesData {
    val exams: List<ExamInfo> = listOf(
        ExamInfo("kcet", "KCET (Karnataka CET)", listOf("PUC Science"), "Typically April / May", "Karnataka 2nd PUC Science students seeking B.E., B.Pharm, Agriculture & Veterinary seats.", "https://cetonline.karnataka.gov.in/kea/", "State merit exam conducted by KEA with govt-quota seats."),
        ExamInfo("neet_ug", "NEET UG", listOf("PUC Science"), "Typically May", "12th / 2nd PUC PCB/PCMB students aiming for MBBS, BDS, AYUSH (BAMS/BHMS) & AIIMS.", "https://neet.nta.nic.in/", "Single national medical entrance exam across India."),
        ExamInfo("jee_main", "JEE Main & Advanced", listOf("PUC Science"), "Typically Jan & Apr (Main); May (Adv)", "12th / 2nd PUC PCM students targeting NITs, IIITs, IITs & IISc.", "https://jeemain.nta.nic.in/", "JEE Main qualifies for NITs/IIITs and serves as gateway to JEE Advanced (IITs)."),
        ExamInfo("cuet_ug", "CUET UG", listOf("PUC Science", "PUC Commerce/Arts"), "Typically May / June", "12th / 2nd PUC students from any stream applying to Central & participating Universities.", "https://exams.nta.ac.in/CUET-UG/", "Covers BA, B.Com, B.Sc, BBA and integrated programs."),
        ExamInfo("ca_foundation", "CA Foundation", listOf("PUC Commerce/Arts", "PUC Science"), "Typically Jan, May & Sept", "12th / 2nd PUC pass students starting Chartered Accountancy with ICAI.", "https://www.icai.org/", "4 papers covering Accounting, Business Laws, Quantitative Aptitude & Economics."),
        ExamInfo("clat", "CLAT UG", listOf("PUC Commerce/Arts", "PUC Science"), "Typically December", "12th / 2nd PUC students seeking 5-year Integrated LL.B at National Law Universities (NLUs).", "https://consortiumofnlus.ac.in/", "Tests comprehension, legal reasoning, logical reasoning & GK."),
        ExamInfo("nata", "NATA", listOf("PUC Science", "Diploma"), "Typically March – July (multiple)", "12th PCM or 10+3 Diploma students applying for 5-year B.Arch architecture degrees.", "https://www.nata.in/", "Tests drawing, visual composition & architectural aptitude."),
        ExamInfo("nda", "NDA (UPSC)", listOf("PUC Science", "PUC Commerce/Arts"), "Typically April & September", "12th / 2nd PUC students aspiring to join Indian Army, Navy or Air Force Academy.", "https://upsc.gov.in/", "Maths + GAT written exam followed by SSB interview."),
        ExamInfo("nchm_jee", "NCHM JEE", listOf("PUC Commerce/Arts", "PUC Science"), "Typically May", "12th / 2nd PUC pass students aiming for B.Sc Hospitality & Hotel Administration (IHMs).", "https://exams.nta.ac.in/NCHM/", "Opens careers in luxury hospitality, aviation & tourism."),
        ExamInfo("dcet", "DCET (Karnataka Diploma CET)", listOf("Diploma"), "Typically May / June", "Final-year Diploma engineering students seeking lateral entry directly to 2nd-year B.E./B.Tech.", "https://cetonline.karnataka.gov.in/kea/", "Saves 1 full year vs starting B.E. from 1st year!"),
        ExamInfo("gate", "GATE", listOf("Graduates"), "Typically February", "Engineering/Science graduates aiming for M.Tech at IITs/IISc/NITs or PSU jobs.", "https://gate2026.iitg.ac.in/", "Score valid for 3 years for higher studies & top PSUs."),
        ExamInfo("pgcet", "Karnataka PGCET", listOf("Graduates"), "Typically July / August", "Graduates in Karnataka applying for govt-quota MBA, MCA & M.Tech seats.", "https://cetonline.karnataka.gov.in/kea/", "Conducted by KEA for Karnataka postgraduate admissions.")
    )

    val comparisonTable: List<ComparisonRow> = listOf(
        ComparisonRow("Duration", "2 Years (11th & 12th)", "3 Years (6 Semesters)", "1 to 2 Years (Trade-based)"),
        ComparisonRow("Focus", "Academic & Theoretical + Entrance Prep", "Practical Engineering + Lab Skills", "Hands-on Trade Mastery & Workshop"),
        ComparisonRow("Earliest Job Readiness", "After Degree (5–7 yrs total)", "Right after 3 yrs (Technician / JE)", "Right after 1–2 yrs + Apprenticeship"),
        ComparisonRow("B.E. / Degree Access", "Direct 1st Year via KCET / JEE", "Direct 2nd Year Lateral Entry via DCET", "Via 2nd-Yr Diploma Lateral Entry → DCET"),
        ComparisonRow("Govt Fee (Karnataka)", "~Rs 2,000 – 5,000 / yr", "~Rs 4,500 – 8,000 / yr", "~Rs 1,200 – 3,000 / yr")
    )

    val scholarships: List<ScholarshipInfo> = listOf(
        ScholarshipInfo("nsp", "National Scholarship Portal (NSP)", "Govt. of India", "Pre/Post-Matric, Merit-cum-Means & Central sector schemes based on income & marks.", "Tuition + maintenance allowance directly to Aadhaar-seeded bank account.", "https://scholarships.gov.in/"),
        ScholarshipInfo("ssp_ka", "Karnataka SSP (State Scholarship Portal)", "Govt. of Karnataka", "Karnataka SC/ST, OBC, Minority & EWS students in PUC, Diploma, ITI & Degree.", "Post-Matric fee reimbursement & Vidyasiri food/hostel assistance.", "https://ssp.postmatric.karnataka.gov.in/"),
        ScholarshipInfo("pragati", "AICTE Pragati Scholarship", "AICTE (MoE)", "Girl students admitted to 1st year / lateral-entry Diploma or Degree technical courses (family income <= 8 LPA).", "Rs 50,000 per year up to 3–4 years.", "https://www.aicte-india.org/schemes/students-development-schemes"),
        ScholarshipInfo("saksham", "AICTE Saksham Scholarship", "AICTE (MoE)", "Differently-abled students (>= 40% disability) admitted to Diploma or Degree technical courses.", "Rs 50,000 per year toward tuition & assistive tools.", "https://www.aicte-india.org/schemes/students-development-schemes")
    )

    val freeLearning: List<LearningPlatform> = listOf(
        LearningPlatform("nptel", "NPTEL", "Free IIT/IISc engineering & science video courses with optional proctored certificate.", "https://nptel.ac.in/"),
        LearningPlatform("swayam", "SWAYAM", "Govt. of India MOOCs from Class 9–12 NCERT (NIOS) up to PG.", "https://swayam.gov.in/"),
        LearningPlatform("skill_india", "Skill India Digital", "Free NSQF skill modules, ITI trade videos & NAPS apprenticeship portal.", "https://www.skillindiadigital.gov.in/"),
        LearningPlatform("khan", "Khan Academy India", "Free Maths, Physics, Chemistry, Biology & Computing in English & regional languages.", "https://www.khanacademy.org/")
    )

    val documentChecklist: List<DocumentChecklistItem> = listOf(
        DocumentChecklistItem("doc_sslc", "10th Marks Card (Original + 3 Copies)", "Mandatory for PUC, Diploma, and ITI merit counselling."),
        DocumentChecklistItem("doc_tc", "Transfer Certificate (TC)", "Required to confirm enrollment at the new school/college."),
        DocumentChecklistItem("doc_study", "7 Years Karnataka Study Certificate", "Needed to claim Karnataka state quota in KEA/DTE."),
        DocumentChecklistItem("doc_caste_income", "Caste & Income Certificate (Nadakacheri / RD)", "Valid RD-number certificate for fee concessions & SSP scholarships."),
        DocumentChecklistItem("doc_aadhaar", "Aadhaar Card (Bank-Seeded)", "Required for DBT scholarship credit & exam KYC."),
        DocumentChecklistItem("doc_sats", "SATS / APAAR Student ID", "Karnataka student tracking number issued by your 10th school."),
        DocumentChecklistItem("doc_photos", "8 Passport Size Photographs", "Used for admission forms, bus pass & ID card."),
        DocumentChecklistItem("doc_bank", "Student Bank Passbook (NPCI Mapped)", "Ensures smooth SSP / NSP scholarship disbursement.")
    )

    val careers: List<CareerExplorerItem> = listOf(
        CareerExplorerItem("car_swe", "Software & AI Engineer", "PUC PCMC or Diploma CSE → B.E./B.Tech CSE", listOf("Python/Java", "DSA", "SQL", "System Design"), "Junior Dev → Senior Engineer → Tech Lead / AI Architect"),
        CareerExplorerItem("car_doc", "Medical Doctor (MBBS)", "PUC PCMB → NEET UG → MBBS", listOf("Biology Depth", "Clinical Empathy", "Diagnostics"), "Intern → Junior Resident → MD/MS Specialist"),
        CareerExplorerItem("car_je", "Junior Engineer (Railways / PWD / ESCOM)", "Diploma (Mech/Civil/EEE) or B.E.", listOf("CAD", "Site/Grid Safety", "Technical Aptitude"), "Junior Engineer → Assistant Engineer → Executive Engineer"),
        CareerExplorerItem("car_ca", "Chartered Accountant (CA)", "PUC Commerce → CA Foundation → Intermediate → Final", listOf("Accounting", "Taxation", "Audit", "Excel"), "Articleship → Associate CA → Partner / CFO"),
        CareerExplorerItem("car_ev", "EV & Industrial Technician", "ITI (Electrician / MMV / Electronics) + NAPS", listOf("Motor Diagnostics", "HV Safety", "Soldering"), "Apprentice → Senior Technician → Workshop Supervisor"),
        CareerExplorerItem("car_law", "Corporate / Litigation Advocate", "Any PUC Stream → CLAT → 5-Yr BA LL.B", listOf("Legal Reasoning", "Drafting", "Public Speaking"), "Junior Counsel → Senior Advocate / Legal Head")
    )

    val quizQuestions: List<QuizQuestion> = listOf(
        QuizQuestion(
            1,
            "How soon do you want to be ready to earn a salary?",
            listOf(
                QuizOption("After 4–6 years of college/university degree", 3, 1, 0),
                QuizOption("In 3 years, while keeping a B.E. option open", 0, 3, 1),
                QuizOption("Within 1–2 years through paid apprenticeship/jobs", 0, 1, 3)
            )
        ),
        QuizQuestion(
            2,
            "Which learning style feels most natural to you?",
            listOf(
                QuizOption("Books, theory, exams, and broad academic subjects", 3, 1, 0),
                QuizOption("Balanced engineering theory + practical lab builds", 1, 3, 1),
                QuizOption("70%+ hands-on workshop, tools, wiring, or machines", 0, 1, 3)
            )
        ),
        QuizQuestion(
            3,
            "Are you aiming for MBBS, IIT/NIT, CA, or CLAT Law?",
            listOf(
                QuizOption("Yes — Medical, IIT/NIT, CA, Law, or Degree", 3, 0, 0),
                QuizOption("I want Engineering via Diploma + DCET lateral entry", 1, 3, 0),
                QuizOption("No — I prefer skilled trades or technical PSU jobs", 0, 1, 3)
            )
        ),
        QuizQuestion(
            4,
            "How comfortable are you with Maths and Science theory exams?",
            listOf(
                QuizOption("Very comfortable — I enjoy deep theory & competitive MCQs", 3, 1, 0),
                QuizOption("Good with applied maths and practical technical diagrams", 1, 3, 1),
                QuizOption("I learn much faster by doing than memorizing textbooks", 0, 1, 3)
            )
        ),
        QuizQuestion(
            5,
            "What matters most to your family budget right now?",
            listOf(
                QuizOption("Can invest 4–6 years in college with scholarships", 3, 1, 0),
                QuizOption("Low govt fee + job backup after 3 years", 0, 3, 1),
                QuizOption("Minimal cost + earning stipend within 1–2 years", 0, 1, 3)
            )
        )
    )
}
