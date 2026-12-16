package com.example.data

data class ExamInfo(
    val id: String,
    val name: String,
    val routeTags: List<String>,
    val goalTags: List<String>,
    val timing: String,
    val whoIsItFor: String,
    val eligibility: String,
    val syllabusOverview: String,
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
        ExamInfo("kcet", "KCET (Karnataka CET)", listOf("PUC Science"), listOf("HIGHER_STUDIES", "PRIVATE_JOB"), "Typically April / May", "Karnataka 2nd PUC Science students seeking B.E., B.Pharm, Agriculture & Veterinary seats.", "2nd PUC / 12th pass with PCM or PCB (45% aggregate, 40% reserved) + Karnataka eligibility.", "1st & 2nd PUC NCERT Physics, Chemistry, Mathematics / Biology.", "https://cetonline.karnataka.gov.in/kea/", "State merit exam conducted by KEA with govt-quota seats."),
        ExamInfo("neet_ug", "NEET UG", listOf("PUC Science"), listOf("HIGHER_STUDIES"), "Typically May", "12th / 2nd PUC PCB/PCMB students aiming for MBBS, BDS, AYUSH (BAMS/BHMS) & AIIMS.", "Class 12 / 2nd PUC with Physics, Chemistry, Biology/Biotech & English (min age 17).", "Class 11 & 12 NCERT Physics, Chemistry, Botany & Zoology (720 marks).", "https://neet.nta.nic.in/", "Single national medical entrance exam across India."),
        ExamInfo("jee_main", "JEE Main & Advanced", listOf("PUC Science"), listOf("HIGHER_STUDIES", "PRIVATE_JOB"), "Typically Jan & Apr (Main); May (Adv)", "12th / 2nd PUC PCM students targeting NITs, IIITs, IITs & IISc.", "Class 12 / 2nd PUC pass with Physics, Chemistry & Mathematics.", "NCERT + Problem solving in Physics, Chemistry & Maths.", "https://jeemain.nta.nic.in/", "JEE Main qualifies for NITs/IIITs and serves as gateway to JEE Advanced (IITs)."),
        ExamInfo("cuet_ug", "CUET UG", listOf("PUC Science", "PUC Commerce/Arts"), listOf("HIGHER_STUDIES"), "Typically May / June", "12th / 2nd PUC students from any stream applying to Central & participating Universities.", "Class 12 / 2nd PUC pass from recognized board.", "Languages + Domain Subjects (Class 12 NCERT) + General Test.", "https://exams.nta.ac.in/CUET-UG/", "Covers BA, B.Com, B.Sc, BBA and integrated programs."),
        ExamInfo("ca_foundation", "CA Foundation", listOf("PUC Commerce/Arts", "PUC Science"), listOf("PRIVATE_JOB", "BUSINESS", "HIGHER_STUDIES"), "Typically Jan, May & Sept", "12th / 2nd PUC pass students starting Chartered Accountancy with ICAI.", "Registered after 10th; appear after 12th / 2nd PUC board exams.", "4 papers: Accounting, Business Laws, Quantitative Aptitude & Business Economics.", "https://www.icai.org/", "Gateway to becoming a Chartered Accountant (ICAI)."),
        ExamInfo("clat", "CLAT UG", listOf("PUC Commerce/Arts", "PUC Science"), listOf("HIGHER_STUDIES", "PRIVATE_JOB"), "Typically December", "12th / 2nd PUC students seeking 5-year Integrated LL.B at National Law Universities (NLUs).", "Class 12 / 2nd PUC pass with 45% (40% SC/ST).", "English, Current Affairs & GK, Legal Reasoning, Logical Reasoning, Quant.", "https://consortiumofnlus.ac.in/", "Tests comprehension, legal reasoning, logical reasoning & GK."),
        ExamInfo("nata", "NATA", listOf("PUC Science", "Diploma"), listOf("HIGHER_STUDIES", "PRIVATE_JOB"), "Typically March – July (multiple)", "12th PCM or 10+3 Diploma students applying for 5-year B.Arch architecture degrees.", "Class 12 PCM or 10+3 Diploma with Mathematics.", "Drawing & Composition + Architectural Aptitude & Visual Reasoning.", "https://www.nata.in/", "Tests drawing, visual composition & architectural aptitude."),
        ExamInfo("nda", "NDA (UPSC)", listOf("PUC Science", "PUC Commerce/Arts"), listOf("GOVERNMENT_JOB", "HIGHER_STUDIES"), "Typically April & September", "12th / 2nd PUC students aspiring to join Indian Army, Navy or Air Force Academy.", "Unmarried 16.5–19.5 yrs; 12th pass (PCM required for Air Force & Navy).", "Paper 1: Mathematics (300 marks) + Paper 2: General Ability Test (600 marks) + SSB.", "https://upsc.gov.in/", "Maths + GAT written exam followed by 5-day SSB interview."),
        ExamInfo("nchm_jee", "NCHM JEE", listOf("PUC Commerce/Arts", "PUC Science"), listOf("PRIVATE_JOB", "HIGHER_STUDIES"), "Typically May", "12th / 2nd PUC pass students aiming for B.Sc Hospitality & Hotel Administration (IHMs).", "12th / 2nd PUC pass with English.", "Numerical Ability, Reasoning, General Knowledge, English & Service Aptitude.", "https://exams.nta.ac.in/NCHM/", "Opens careers in luxury hospitality, aviation & tourism."),
        ExamInfo("dcet", "DCET (Karnataka Diploma CET)", listOf("Diploma"), listOf("HIGHER_STUDIES", "PRIVATE_JOB"), "Typically May / June", "Final-year Diploma engineering students seeking lateral entry directly to 2nd-year B.E./B.Tech.", "3-year Diploma (45% aggregate, 40% reserved) in relevant branch.", "Engineering Mathematics, Statistics & Analytics, IT Skills, Fundamentals of Electrical/Mech/Core Branch.", "https://cetonline.karnataka.gov.in/kea/", "Saves 1 full year vs starting B.E. from 1st year!"),
        ExamInfo("gate", "GATE", listOf("Graduates"), listOf("HIGHER_STUDIES", "GOVERNMENT_JOB"), "Typically February", "Engineering/Science graduates aiming for M.Tech at IITs/IISc/NITs or PSU jobs.", "3rd year / Final year / Pass in B.E./B.Tech, B.Arch, M.Sc, or MCA.", "General Aptitude (15 marks) + Engineering Mathematics + Core Branch Syllabus (85 marks).", "https://gate2026.iitg.ac.in/", "Score valid for 3 years for higher studies & top PSUs."),
        ExamInfo("pgcet", "Karnataka PGCET", listOf("Graduates"), listOf("HIGHER_STUDIES"), "Typically July / August", "Graduates in Karnataka applying for govt-quota MBA, MCA & M.Tech seats.", "Bachelor's degree with 50% (45% reserved) in relevant discipline.", "MBA: Proficiency in English, GK, Reasoning, Quant. MCA/M.Tech: Core UG subjects.", "https://cetonline.karnataka.gov.in/kea/", "Conducted by KEA for Karnataka postgraduate admissions."),
        ExamInfo("rrb_je_exam", "RRB JE / ALP & Technician", listOf("Diploma", "ITI", "Graduates"), listOf("GOVERNMENT_JOB", "EARLY_JOB"), "As per Railway CEN Schedule", "ITI, Diploma & B.E. candidates targeting permanent Indian Railways engineering & technical posts.", "ALP/Tech: 10th + ITI or Diploma. JE: 3-yr Diploma or B.E./B.Tech.", "CBT-1: Maths, Reasoning, General Science, GK. CBT-2: Technical Core + Physics/Basics.", "https://www.rrbbnc.gov.in/", "High-volume central govt technical recruitment."),
        ExamInfo("ssc_cgl_je", "SSC CGL & SSC JE", listOf("Diploma", "Graduates"), listOf("GOVERNMENT_JOB"), "Typically June – November", "Diploma/BE (SSC JE) or Any Graduate (SSC CGL) targeting Central Govt ministries & CPWD/MES.", "SSC JE: Diploma/BE (Civil/Mech/EEE). SSC CGL: Bachelor's degree in any stream.", "Quantitative Aptitude, General Intelligence & Reasoning, English, GK / Core Engg.", "https://ssc.gov.in/", "Covers Inspector (Income Tax/GST), ASO & Junior Engineer posts."),
        ExamInfo("kpsc_exam", "KPSC KAS / FDA / SDA & KPTCL", listOf("PUC Commerce/Arts", "PUC Science", "Diploma", "Graduates"), listOf("GOVERNMENT_JOB"), "As per KPSC / KEA Calendar", "Karnataka candidates targeting state administrative & power utility (KPTCL/ESCOM) roles.", "SDA: 2nd PUC. FDA / KAS: Degree. KPTCL JE/AE: Diploma/BE EEE.", "General Studies, Karnataka History & Geography, Kannada/English & Technical Paper (for JE/AE).", "https://kpsc.kar.nic.in/", "Premier Karnataka state government career exams."),
        ExamInfo("upsc_cse_exam", "UPSC Civil Services (IAS / IPS / IFS)", listOf("Graduates"), listOf("GOVERNMENT_JOB"), "Typically May (Prelims) & Sept (Mains)", "Graduates from Arts, Science, Commerce, or Engineering aiming for All-India Civil Services.", "Bachelor's degree in any discipline (age 21–32 base).", "Prelims: GS + CSAT. Mains: Essay, GS I–IV, 2 Optional Papers + Personality Test.", "https://upsc.gov.in/", "Highest administrative career route in India."),
        ExamInfo("ibps_po_exam", "IBPS / SBI PO & Clerk", listOf("Graduates"), listOf("GOVERNMENT_JOB"), "Typically Aug – Dec", "Commerce & any stream graduates seeking Officer & Clerk posts in public sector banks.", "Graduation in any stream + working computer knowledge.", "Prelims & Mains: Quantitative Aptitude, Reasoning, English, Banking & Financial Awareness.", "https://www.ibps.in/", "Consistent annual banking recruitment with fast career growth."),
        ExamInfo("tet_exam", "KTET / CTET (Govt Teaching)", listOf("PUC Commerce/Arts", "PUC Science", "Graduates"), listOf("GOVERNMENT_JOB"), "Typically Twice a Year", "2nd PUC + D.El.Ed or Degree + B.Ed candidates aiming for Govt & Aided school teaching.", "D.El.Ed (Paper 1: Classes 1–5) or B.Ed + Degree (Paper 2: Classes 6–8).", "Child Development & Pedagogy, Language I (Kannada/English), Language II, Maths/Science or Social Studies.", "https://schooleducation.karnataka.gov.in/", "Mandatory eligibility test before GPSTR/HSTR teacher recruitment."),
        ExamInfo("ksp_psi_exam", "KSP PSI / Constable & CAPF AC", listOf("PUC Commerce/Arts", "PUC Science", "Graduates"), listOf("GOVERNMENT_JOB"), "As per KSP / UPSC Notification", "Youth passionate about policing, law & order: Karnataka Police Constable (PUC), PSI (Any Degree), or UPSC CAPF Assistant Commandant.", "PC: 2nd PUC / 12th. PSI / CAPF AC: Any Bachelor's degree + physical endurance standards (ET/PST).", "Endurance Run + Written GK, Mental Ability, Essay/Precis & Current Affairs.", "https://ksp.karnataka.gov.in/", "Direct uniformed police leadership route without waiting for UPSC CSE."),
        ExamInfo("forest_exam", "UPSC IFoS & KPSC Forest Officer (ACF / RFO)", listOf("Graduates"), listOf("GOVERNMENT_JOB"), "Typically May (Prelims) / State Calendar", "Science, Agriculture, Forestry & Engineering graduates passionate about forests, wildlife & conservation.", "Bachelor's degree in Forestry, Agriculture, Science (Botany/Zoology/Chem/Maths/Physics) or Engineering.", "GS + CSAT + Optional Science/Forestry papers + Physical walking test (25 km in 4 hrs).", "https://aranya.gov.in/", "Leads to Assistant Conservator of Forests (ACF), Range Forest Officer (RFO) & IFS."),
        ExamInfo("nift_nid_uceed", "NIFT / NID / UCEED (Fashion & Design)", listOf("PUC Science", "PUC Commerce/Arts", "Diploma"), listOf("HIGHER_STUDIES", "PRIVATE_JOB", "BUSINESS"), "Typically Jan / Feb", "Creative students from any stream aiming for B.Des Fashion Design, B.FTech Apparel Production, or Product Design.", "10+2 / 2nd PUC pass (any stream for B.Des; PCM for B.FTech) or 3-yr Diploma.", "Creative Ability Test (CAT sketching), General Ability Test (GAT) & Studio/Situation Test.", "https://www.nift.ac.in/", "India's premier gateway to Fashion Houses, Design Studios & own labels."),
        ExamInfo("ugc_net_exam", "UGC-NET / CSIR-NET & KSET (Professor)", listOf("Graduates"), listOf("GOVERNMENT_JOB", "HIGHER_STUDIES"), "Typically June & December", "Postgraduates aspiring to become College Assistant Professors or Ph.D. Junior Research Fellows (JRF).", "Master's degree (M.A./M.Sc./M.Com/M.Tech) with 55% (50% reserved) or final-year PG.", "Paper 1: Teaching & Research Aptitude + Paper 2: Specialized Subject (100 MCQs).", "https://ugcnet.nta.ac.in/", "Mandatory eligibility for University & Degree College Assistant Professor posts.")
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
        CareerExplorerItem("car_law", "Corporate / Litigation Advocate", "Any PUC Stream → CLAT → 5-Yr BA LL.B", listOf("Legal Reasoning", "Drafting", "Public Speaking"), "Junior Counsel → Senior Advocate / Legal Head"),
        CareerExplorerItem("car_police", "Police Officer (PSI / CAPF / IPS)", "2nd PUC (PC) or Any Degree (PSI / UPSC IPS)", listOf("Physical Endurance", "Polity & BNS Law", "Aptitude"), "Constable / SI → Inspector / DySP → SP / IG"),
        CareerExplorerItem("car_forest", "Forest Officer (RFO / ACF / IFS)", "PUC Science → B.Sc Forestry / Science / B.E. → KPSC / UPSC IFoS", listOf("Wildlife Ecology", "GIS Mapping", "Endurance"), "Range Forest Officer → ACF → DFO / Conservator"),
        CareerExplorerItem("car_fashion", "Fashion Designer & Stylist", "Any PUC or Diploma ADFT → NIFT / NID B.Des", listOf("Fashion Sketching", "Pattern Draping", "Apparel CAD"), "Assistant Designer → Lead Stylist / Own Label"),
        CareerExplorerItem("car_biz", "Businessman / Startup Founder", "Commerce / Tech / Vocational + Business & Finance Skills", listOf("Unit Economics", "Digital Sales", "GST & Ops"), "Solopreneur / MSME → Brand Owner / Scale-up"),
        CareerExplorerItem("car_prof", "College Professor & Researcher", "UG + Master's Degree → UGC-NET / KSET + Ph.D.", listOf("Subject Depth", "Research Writing", "Pedagogy"), "Assistant Professor → Associate Prof → Professor / Dean")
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
