package com.example.data

enum class BoardType(val id: String, val labelEn: String, val labelKn: String, val description: String) {
    SSLC("SSLC", "Karnataka State SSLC", "ಕರ್ನಾಟಕ ರಾಜ್ಯ SSLC", "KSEAB 10th Standard — direct eligibility for Karnataka PU, DTE Diploma & ITI counselling."),
    CBSE("CBSE", "CBSE Class 10", "CBSE 10ನೇ ತರಗತಿ", "Central Board 10th — eligible for PU/11-12, Diploma, ITI, JEE/NEET & national pathways.")
}

enum class RouteType(
    val id: String,
    val titleEn: String,
    val titleKn: String,
    val duration: String,
    val summary: String,
    val discoverLevel: String
) {
    PUC(
        id = "PUC",
        titleEn = "Pre-University (PUC / 11th–12th)",
        titleKn = "ಪಿಯುಸಿ (PUC / 11–12ನೇ ತರಗತಿ)",
        duration = "2 Years",
        summary = "Academic track leading to Engineering, Medicine, Commerce, Law, Design & Degree colleges.",
        discoverLevel = "PUC"
    ),
    DIPLOMA(
        id = "DIPLOMA",
        titleEn = "Polytechnic Diploma",
        titleKn = "ಪಾಲಿಟೆಕ್ನಿಕ್ ಡಿಪ್ಲೊಮಾ",
        duration = "3 Years",
        summary = "Hands-on engineering & technology track with direct 2nd-year B.E. lateral entry via DCET or early technician jobs.",
        discoverLevel = "DIPLOMA"
    ),
    ITI(
        id = "ITI",
        titleEn = "Industrial Training (ITI)",
        titleKn = "ಕೈಗಾರಿಕಾ ತರಬೇತಿ (ITI)",
        duration = "1–2 Years",
        summary = "Skill-focused NCVT/SCVT trades for fast employment, paid apprenticeships (NAPS) & lateral entry to Diploma.",
        discoverLevel = "ITI"
    )
}

data class SkillItem(
    val id: String,
    val title: String,
    val description: String
)

data class TimelineStep(
    val stage: String,
    val title: String,
    val detail: String
)

data class ExplorePath(
    val id: String,
    val route: RouteType,
    val category: String,
    val title: String,
    val subtitle: String,
    val duration: String,
    val eligibility: String,
    val lateralEntryHighlight: String? = null,
    val entranceExams: List<String>,
    val higherEducationOptions: List<String>,
    val careerOptions: List<String>,
    val skills: List<SkillItem>,
    val timeline: List<TimelineStep>,
    val discoverStreamTag: String
)

object ExploreData {
    val paths: List<ExplorePath> = listOf(
        // --- PUC SCIENCE ---
        ExplorePath(
            id = "puc_pcmb",
            route = RouteType.PUC,
            category = "Science",
            title = "PCMB (Physics, Chemistry, Maths, Biology)",
            subtitle = "Keeps both Medical and Engineering doors open",
            duration = "2 Years (1st & 2nd PUC)",
            eligibility = "Pass in 10th (SSLC / CBSE / ICSE). Recommended 60%+ in Science & Maths.",
            entranceExams = listOf("KCET", "NEET UG", "JEE Main", "CUET UG", "IISER IAT"),
            higherEducationOptions = listOf(
                "MBBS / BDS / BAMS / BHMS / B.Sc Nursing",
                "B.E. / B.Tech (all branches via KCET/JEE)",
                "B.Pharm / Pharm.D / Biotechnology",
                "B.Sc Honours / Integrated M.Sc"
            ),
            careerOptions = listOf(
                "Doctor / Surgeon / Public Health Specialist",
                "Biomedical / Biotechnology Engineer",
                "Pharmacist / Clinical Researcher",
                "Data Scientist / Pure Scientist"
            ),
            skills = listOf(
                SkillItem("pcmb_1", "NCERT Conceptual Mastery", "Master Class 11–12 NCERT diagrams and derivations."),
                SkillItem("pcmb_2", "Scientific Lab Observation", "Practice titration, microscopy, and circuit measurements."),
                SkillItem("pcmb_3", "MCQ Speed & Accuracy", "Solve 45-question timed Physics/Bio drills weekly."),
                SkillItem("pcmb_4", "Scientific Calculators & Graphing", "Analyze experimental error and plot trends.")
            ),
            timeline = listOf(
                TimelineStep("10th Pass", "SSLC / CBSE", "Build strong Science & Maths basics"),
                TimelineStep("2 Years", "1st & 2nd PUC PCMB", "Prepare board + KCET / NEET / JEE"),
                TimelineStep("3–5.5 Years", "MBBS / B.E. / B.Sc", "Admission via merit & entrance rank"),
                TimelineStep("Growth", "Specialist / Engineer", "Residency, M.Tech, or Industry R&D")
            ),
            discoverStreamTag = "Science"
        ),
        ExplorePath(
            id = "puc_pcmc",
            route = RouteType.PUC,
            category = "Science",
            title = "PCMC (Physics, Chemistry, Maths, Computer Science)",
            subtitle = "Top choice for Software, AI, Data & Engineering",
            duration = "2 Years (1st & 2nd PUC)",
            eligibility = "Pass in 10th (SSLC / CBSE / ICSE).",
            entranceExams = listOf("KCET", "JEE Main", "JEE Advanced", "COMEDK", "CUET UG"),
            higherEducationOptions = listOf(
                "B.E. / B.Tech in CSE, AI & ML, ISE, ECE",
                "BCA / B.Sc Computer Science & Data Science",
                "B.Arch (with NATA)",
                "Integrated M.Tech"
            ),
            careerOptions = listOf(
                "Software Engineer / Full-Stack Developer",
                "AI / Machine Learning Engineer",
                "Cybersecurity Analyst",
                "Product Engineer / Cloud Architect"
            ),
            skills = listOf(
                SkillItem("pcmc_1", "Python & C++ Problem Solving", "Write loops, functions, and data structures cleanly."),
                SkillItem("pcmc_2", "SQL & Relational Logic", "Query and normalize relational tables."),
                SkillItem("pcmc_3", "Calculus & Vector Algebra", "Master JEE/KCET core math problem solving."),
                SkillItem("pcmc_4", "Git & Mini Portfolio Project", "Build and host one working console/web project.")
            ),
            timeline = listOf(
                TimelineStep("10th Pass", "SSLC / CBSE", "Strong Maths & logical curiosity"),
                TimelineStep("2 Years", "PUC PCMC", "Python, SQL, Physics, Chemistry & Maths"),
                TimelineStep("4 Years", "B.E. / B.Tech / BCA", "Internships, hackathons & placement prep"),
                TimelineStep("Growth", "Tech Lead / AI Architect", "Product companies or M.Tech / MS")
            ),
            discoverStreamTag = "Computer"
        ),
        ExplorePath(
            id = "puc_pcme",
            route = RouteType.PUC,
            category = "Science",
            title = "PCME (Physics, Chemistry, Maths, Electronics)",
            subtitle = "Ideal for VLSI, Robotics, IoT & Embedded Hardware",
            duration = "2 Years (1st & 2nd PUC)",
            eligibility = "Pass in 10th (SSLC / CBSE / ICSE).",
            entranceExams = listOf("KCET", "JEE Main", "COMEDK", "NATA"),
            higherEducationOptions = listOf(
                "B.E. / B.Tech in ECE, EEE, Robotics, Mechatronics",
                "B.Sc Electronics / Instrumentation"
            ),
            careerOptions = listOf(
                "VLSI / Semiconductor Chip Designer",
                "Embedded Systems & IoT Engineer",
                "Robotics & Automation Specialist",
                "Telecom Network Engineer"
            ),
            skills = listOf(
                SkillItem("pcme_1", "Breadboard & Digital Logic", "Build logic gates, flip-flops, and timer circuits."),
                SkillItem("pcme_2", "Arduino / Microcontroller Basics", "Read sensors and control actuators in C."),
                SkillItem("pcme_3", "Circuit Analysis & Multimeter", "Measure voltage, current, and troubleshoot faults.")
            ),
            timeline = listOf(
                TimelineStep("10th Pass", "SSLC / CBSE", "Interest in gadgets and physics"),
                TimelineStep("2 Years", "PUC PCME", "Analog, digital electronics & PCM"),
                TimelineStep("4 Years", "B.E. ECE / EEE", "Chip design labs & embedded internships"),
                TimelineStep("Growth", "Hardware / VLSI Lead", "Semiconductor & EV R&D")
            ),
            discoverStreamTag = "Electronics"
        ),
        ExplorePath(
            id = "puc_pcms",
            route = RouteType.PUC,
            category = "Science",
            title = "PCMS (Physics, Chemistry, Maths, Statistics)",
            subtitle = "Strong analytical base for Data Science, Actuary & FinTech",
            duration = "2 Years (1st & 2nd PUC)",
            eligibility = "Pass in 10th (SSLC / CBSE / ICSE).",
            entranceExams = listOf("KCET", "JEE Main", "CUET UG", "ISI / CMI"),
            higherEducationOptions = listOf(
                "B.Stat / B.Sc Statistics & Data Analytics",
                "B.E. / B.Tech in Data Science / CSE",
                "B.A. / B.Sc Economics & Actuarial Science"
            ),
            careerOptions = listOf(
                "Data Analyst / Statistician",
                "Actuarial Analyst (Insurance & Risk)",
                "Quantitative Researcher",
                "Business Intelligence Engineer"
            ),
            skills = listOf(
                SkillItem("pcms_1", "Probability & Distributions", "Apply Bayes theorem, binomial & normal curves."),
                SkillItem("pcms_2", "Spreadsheets & Data Charts", "Analyze real datasets using pivot tables."),
                SkillItem("pcms_3", "Hypothesis Testing", "Interpret p-values, variance, and correlation.")
            ),
            timeline = listOf(
                TimelineStep("10th Pass", "SSLC / CBSE", "Comfort with numbers & graphs"),
                TimelineStep("2 Years", "PUC PCMS", "Statistics + PCM foundation"),
                TimelineStep("3–4 Years", "B.Stat / B.Tech DS", "Analytics projects & internships"),
                TimelineStep("Growth", "Data Scientist / Actuary", "FinTech, AI & policy research")
            ),
            discoverStreamTag = "Science"
        ),

        // --- PUC COMMERCE & ARTS ---
        ExplorePath(
            id = "puc_commerce",
            route = RouteType.PUC,
            category = "Commerce",
            title = "Commerce (CEBA / HEBA / MSBA)",
            subtitle = "Gateway to CA, Finance, Business, Law & Management",
            duration = "2 Years (1st & 2nd PUC)",
            eligibility = "Pass in 10th (SSLC / CBSE / ICSE).",
            entranceExams = listOf("CA Foundation", "CUET UG", "CLAT", "IPM / BBA Entrances"),
            higherEducationOptions = listOf(
                "B.Com / B.Com (Hons) + CA / CMA / CS",
                "BBA / BBM / Integrated MBA",
                "BA LL.B / BBA LL.B (5-year Law)",
                "BCA (available with Basic Maths / Computer Science)"
            ),
            careerOptions = listOf(
                "Chartered Accountant (CA)",
                "Financial Analyst / Investment Banker",
                "Corporate Lawyer / Company Secretary",
                "Product Manager / Entrepreneur"
            ),
            skills = listOf(
                SkillItem("comm_1", "Accounting & Balance Sheets", "Prepare trial balance, P&L, and cash flow."),
                SkillItem("comm_2", "Excel & Financial Formulas", "Use XLOOKUP, NPV, IRR, and GST templates."),
                SkillItem("comm_3", "Business Communication", "Write crisp executive summaries and pitches."),
                SkillItem("comm_4", "Indian Tax & Economics Basics", "Understand RBI policy, GST, and budgeting.")
            ),
            timeline = listOf(
                TimelineStep("10th Pass", "SSLC / CBSE", "Choose Accountancy, Business, Economics + CS/Stats"),
                TimelineStep("2 Years", "PUC Commerce", "Clear CA Foundation or CUET/CLAT"),
                TimelineStep("3–5 Years", "B.Com / BBA / Law", "Articleship or corporate internships"),
                TimelineStep("Growth", "CA / Finance Lead", "CFO track, consulting or venture")
            ),
            discoverStreamTag = "Commerce"
        ),
        ExplorePath(
            id = "puc_arts",
            route = RouteType.PUC,
            category = "Arts",
            title = "Arts & Humanities (HEPS / HEGK)",
            subtitle = "Civil Services, Law, Journalism, Psychology & Design",
            duration = "2 Years (1st & 2nd PUC)",
            eligibility = "Pass in 10th (SSLC / CBSE / ICSE).",
            entranceExams = listOf("CLAT", "CUET UG", "NID / UCEED", "NCHM JEE"),
            higherEducationOptions = listOf(
                "BA (History, Economics, Political Science, Sociology, Psychology)",
                "BA LL.B (5-year Integrated Law)",
                "B.Des / B.J.M.C (Journalism & Mass Comm)",
                "BHM (Hotel & Hospitality Management)"
            ),
            careerOptions = listOf(
                "Civil Services (IAS / KAS / IPS)",
                "Advocate / Legal Counsel",
                "Psychologist / UX Researcher",
                "Journalist / Policy Analyst / Educator"
            ),
            skills = listOf(
                SkillItem("arts_1", "Critical Reading & Essay Writing", "Structure balanced arguments with evidence."),
                SkillItem("arts_2", "Current Affairs & Constitution", "Track Indian polity, economy, and state governance."),
                SkillItem("arts_3", "Research & Survey Methods", "Conduct interviews and synthesize insights.")
            ),
            timeline = listOf(
                TimelineStep("10th Pass", "SSLC / CBSE", "Pick HEPS / Psychology / Optional Kannada/English"),
                TimelineStep("2 Years", "PUC Arts", "Build reading depth & CLAT/CUET prep"),
                TimelineStep("3–5 Years", "BA / LL.B / B.Des", "Debate, internships & UPSC/KPSC base"),
                TimelineStep("Growth", "Officer / Counsel / Designer", "Public leadership or creative media")
            ),
            discoverStreamTag = "Arts"
        ),

        // --- DIPLOMA (POLYTECHNIC) ---
        ExplorePath(
            id = "dip_cs",
            route = RouteType.DIPLOMA,
            category = "Engineering Diploma",
            title = "Diploma in Computer Science & Engg",
            subtitle = "Practical coding, networking & direct 2nd-year B.E. via DCET",
            duration = "3 Years (6 Semesters)",
            eligibility = "Pass in 10th (SSLC / CBSE) with minimum 35% aggregate (Karnataka DTE merit).",
            lateralEntryHighlight = "Lateral Entry: Direct admission to 2nd Year (3rd Semester) B.E./B.Tech via DCET!",
            entranceExams = listOf("DTE Karnataka Merit Counselling", "DCET (after Diploma for B.E. 2nd yr)"),
            higherEducationOptions = listOf(
                "B.E. / B.Tech CSE / AI / ISE (2nd Year Lateral Entry via DCET)",
                "BCA / B.Sc IT",
                "Post-Diploma in Cloud / Cybersecurity"
            ),
            careerOptions = listOf(
                "Junior Software Developer / Web Developer",
                "IT Support & Network Administrator",
                "QA Test Engineer",
                "Cloud Operations Associate"
            ),
            skills = listOf(
                SkillItem("dcs_1", "Java / Python & Web Stack", "Build responsive apps with HTML, JS, and SQL."),
                SkillItem("dcs_2", "Linux & Computer Networks", "Configure IP addressing, SSH, and firewalls."),
                SkillItem("dcs_3", "Final-Year Capstone App", "Deploy a real-world project for industry viva."),
                SkillItem("dcs_4", "DCET Engineering Maths", "Prepare Diploma-to-Degree math early.")
            ),
            timeline = listOf(
                TimelineStep("10th Pass", "SSLC / CBSE", "Apply via DTE Karnataka Polytechnic Portal"),
                TimelineStep("3 Years", "Diploma CSE", "Labs, internship & final capstone"),
                TimelineStep("Choice", "Job OR DCET → B.E.", "Start earning or join B.E. 2nd year directly"),
                TimelineStep("Growth", "Software Engineer", "Full B.E. degree in 3 extra years")
            ),
            discoverStreamTag = "Diploma"
        ),
        ExplorePath(
            id = "dip_mech",
            route = RouteType.DIPLOMA,
            category = "Engineering Diploma",
            title = "Diploma in Mechanical Engineering",
            subtitle = "CAD/CAM, manufacturing, EV powertrains & industrial maintenance",
            duration = "3 Years (6 Semesters)",
            eligibility = "Pass in 10th (SSLC / CBSE) with 35%+ aggregate.",
            lateralEntryHighlight = "Lateral Entry: Direct admission to 2nd Year B.E. Mechanical / Industrial via DCET!",
            entranceExams = listOf("DTE Karnataka Merit", "DCET (post-diploma)"),
            higherEducationOptions = listOf(
                "B.E. Mechanical / Mechatronics / Aerospace (Lateral Entry via DCET)",
                "Tool & Die Post-Diploma (GTTC / NTTF)"
            ),
            careerOptions = listOf(
                "CAD Design Technician (SolidWorks / AutoCAD)",
                "Production / Quality Control Supervisor",
                "CNC Programmer",
                "PSU / Railway Junior Engineer (RRB JE)"
            ),
            skills = listOf(
                SkillItem("dmech_1", "2D & 3D CAD Modelling", "Draft engineering drawings in AutoCAD & SolidWorks."),
                SkillItem("dmech_2", "CNC & Lathe Workshop", "Interpret tolerances (GD&T) and machine parts."),
                SkillItem("dmech_3", "Thermodynamics & Fluid Lab", "Test pumps, engines, and HVAC rigs.")
            ),
            timeline = listOf(
                TimelineStep("10th Pass", "SSLC / CBSE", "DTE Polytechnic merit seat"),
                TimelineStep("3 Years", "Diploma Mechanical", "Workshop practice + industrial internship"),
                TimelineStep("Choice", "PSU / Factory OR DCET", "RRB JE / MNC plant or B.E. 2nd year"),
                TimelineStep("Growth", "Design / Plant Manager", "EV, Aerospace or Manufacturing lead")
            ),
            discoverStreamTag = "Diploma"
        ),
        ExplorePath(
            id = "dip_civil",
            route = RouteType.DIPLOMA,
            category = "Engineering Diploma",
            title = "Diploma in Civil Engineering",
            subtitle = "Surveying, structural drafting, smart cities & PWD roles",
            duration = "3 Years (6 Semesters)",
            eligibility = "Pass in 10th (SSLC / CBSE) with 35%+ aggregate.",
            lateralEntryHighlight = "Lateral Entry: Direct admission to 2nd Year B.E. Civil via DCET!",
            entranceExams = listOf("DTE Karnataka Merit", "DCET (post-diploma)"),
            higherEducationOptions = listOf(
                "B.E. Civil Engineering (Lateral Entry via DCET)",
                "Certificate in BIM / Revit Architecture"
            ),
            careerOptions = listOf(
                "Site Supervisor / Junior Engineer (PWD / BBMP / Metro)",
                "AutoCAD & Revit Structural Drafter",
                "Quantity Surveyor & Estimator",
                "Licensed Building Surveyor"
            ),
            skills = listOf(
                SkillItem("dciv_1", "Total Station & Surveying", "Measure levels, contours, and site layouts."),
                SkillItem("dciv_2", "AutoCAD Civil & Estimation", "Calculate concrete, steel BOQ, and costs."),
                SkillItem("dciv_3", "Concrete & Soil Lab Testing", "Run slump, compression, and sieve tests.")
            ),
            timeline = listOf(
                TimelineStep("10th Pass", "SSLC / CBSE", "DTE Polytechnic admission"),
                TimelineStep("3 Years", "Diploma Civil", "Survey camp + site internship"),
                TimelineStep("Choice", "JE / Contractor OR DCET", "Public works / infra or B.E. 2nd year"),
                TimelineStep("Growth", "Project / Structural Eng", "Infra & urban development")
            ),
            discoverStreamTag = "Diploma"
        ),
        ExplorePath(
            id = "dip_eee",
            route = RouteType.DIPLOMA,
            category = "Engineering Diploma",
            title = "Diploma in Electrical & Electronics (EEE)",
            subtitle = "Power grids, solar energy, EV motors & industrial automation",
            duration = "3 Years (6 Semesters)",
            eligibility = "Pass in 10th (SSLC / CBSE) with 35%+ aggregate.",
            lateralEntryHighlight = "Lateral Entry: Direct admission to 2nd Year B.E. EEE via DCET!",
            entranceExams = listOf("DTE Karnataka Merit", "DCET (post-diploma)"),
            higherEducationOptions = listOf(
                "B.E. EEE / Renewable Energy (Lateral Entry via DCET)",
                "PLC & SCADA Industrial Automation"
            ),
            careerOptions = listOf(
                "Junior Engineer (BESCOM / KPTCL / Railways)",
                "Solar PV & EV Charging Technician",
                "PLC Automation & Panel Engineer"
            ),
            skills = listOf(
                SkillItem("deee_1", "Motor Winding & Switchgear", "Test transformers, relays, and circuit breakers."),
                SkillItem("deee_2", "PLC Ladder Logic", "Program industrial conveyors and sensors."),
                SkillItem("deee_3", "Electrical Safety & Earthing", "Follow IE rules and load calculations.")
            ),
            timeline = listOf(
                TimelineStep("10th Pass", "SSLC / CBSE", "DTE Polytechnic admission"),
                TimelineStep("3 Years", "Diploma EEE", "Power labs + substation visit"),
                TimelineStep("Choice", "ESCOM / Plant OR DCET", "Govt utility exam or B.E. 2nd year"),
                TimelineStep("Growth", "Power / EV Systems Lead", "Clean energy & smart grids")
            ),
            discoverStreamTag = "Diploma"
        ),
        ExplorePath(
            id = "dip_ece",
            route = RouteType.DIPLOMA,
            category = "Engineering Diploma",
            title = "Diploma in Electronics & Communication (ECE)",
            subtitle = "PCB design, telecom, embedded C & semiconductor testing",
            duration = "3 Years (6 Semesters)",
            eligibility = "Pass in 10th (SSLC / CBSE) with 35%+ aggregate.",
            lateralEntryHighlight = "Lateral Entry: Direct admission to 2nd Year B.E. ECE via DCET!",
            entranceExams = listOf("DTE Karnataka Merit", "DCET (post-diploma)"),
            higherEducationOptions = listOf(
                "B.E. ECE / Embedded & VLSI (Lateral Entry via DCET)"
            ),
            careerOptions = listOf(
                "PCB Assembly & Testing Engineer",
                "Embedded Firmware Technician",
                "Telecom Field Engineer (5G / Fiber)"
            ),
            skills = listOf(
                SkillItem("dece_1", "PCB Soldering & KiCad", "Design and assemble dual-layer PCBs."),
                SkillItem("dece_2", "Oscilloscope & Signal Debug", "Inspect waveforms, UART, and I2C buses."),
                SkillItem("dece_3", "Embedded C on ARM / AVR", "Interface displays, Wi-Fi, and ADCs.")
            ),
            timeline = listOf(
                TimelineStep("10th Pass", "SSLC / CBSE", "DTE Polytechnic admission"),
                TimelineStep("3 Years", "Diploma ECE", "Hardware labs + electronics internship"),
                TimelineStep("Choice", "Electronics Mfg OR DCET", "Semiconductor/telecom job or B.E. 2nd year"),
                TimelineStep("Growth", "Hardware Systems Eng", "Aerospace, defence & consumer tech")
            ),
            discoverStreamTag = "Diploma"
        ),
        ExplorePath(
            id = "dip_auto",
            route = RouteType.DIPLOMA,
            category = "Engineering Diploma",
            title = "Diploma in Automobile Engineering",
            subtitle = "EV battery packs, diagnostics, chassis & fleet tech",
            duration = "3 Years (6 Semesters)",
            eligibility = "Pass in 10th (SSLC / CBSE) with 35%+ aggregate.",
            lateralEntryHighlight = "Lateral Entry: Direct admission to 2nd Year B.E. Automobile / Mechanical via DCET!",
            entranceExams = listOf("DTE Karnataka Merit", "DCET (post-diploma)"),
            higherEducationOptions = listOf(
                "B.E. Automobile / Mechanical (Lateral Entry via DCET)"
            ),
            careerOptions = listOf(
                "EV Powertrain & Battery Technician",
                "Service Advisor & Diagnostics Specialist",
                "OEM Quality & Testing Associate"
            ),
            skills = listOf(
                SkillItem("dauto_1", "OBD-II Vehicle Diagnostics", "Read fault codes and ECU sensor live data."),
                SkillItem("dauto_2", "EV High-Voltage Safety", "Understand BMS, traction motors, and thermal cooling."),
                SkillItem("dauto_3", "Engine & Transmission Overhaul", "Service clutches, brakes, and suspension.")
            ),
            timeline = listOf(
                TimelineStep("10th Pass", "SSLC / CBSE", "DTE Polytechnic admission"),
                TimelineStep("3 Years", "Diploma Automobile", "Service bay labs + OEM internship"),
                TimelineStep("Choice", "Auto OEM OR DCET", "EV/Auto job or B.E. 2nd year"),
                TimelineStep("Growth", "EV R&D / Service Head", "Next-gen mobility sector")
            ),
            discoverStreamTag = "Diploma"
        ),
        ExplorePath(
            id = "dip_fashion",
            route = RouteType.DIPLOMA,
            category = "Design & Apparel Diploma",
            title = "Diploma in Apparel Design & Fabrication (ADFT)",
            subtitle = "Fashion illustration, garment construction, textile CAD & boutique entrepreneurship",
            duration = "3 Years (6 Semesters)",
            eligibility = "Pass in 10th (SSLC / CBSE) with 35%+ aggregate (Karnataka DTE Polytechnic merit).",
            lateralEntryHighlight = "Creative Career Launch: Direct apparel industry jobs, NIFT lateral/B.Des prep, or own fashion studio!",
            entranceExams = listOf("DTE Karnataka Merit Counselling", "NIFT / NID Lateral / B.Des"),
            higherEducationOptions = listOf(
                "B.Des Fashion Design / B.Sc Fashion & Apparel Design",
                "NIFT / NID Postgraduate Diploma tracks",
                "Boutique & D2C Fashion Brand Entrepreneurship"
            ),
            careerOptions = listOf(
                "Fashion Designer & Apparel Merchandiser",
                "Pattern Master & Garment CAD Specialist",
                "Costume Stylist / Boutique Founder"
            ),
            skills = listOf(
                SkillItem("dfash_1", "Fashion Sketching & Draping", "Draw croquis figures and drape silhouettes on dress forms."),
                SkillItem("dfash_2", "Pattern Making & Tailoring", "Draft, cut, and stitch custom ethnic and western garments."),
                SkillItem("dfash_3", "Textile Testing & Surface Design", "Identify fabrics, natural dyes, embroidery, and CAD prints.")
            ),
            timeline = listOf(
                TimelineStep("10th Pass", "SSLC / CBSE", "DTE Polytechnic ADFT / Costume Design seat"),
                TimelineStep("3 Years", "Diploma Fashion / ADFT", "Garment studio, CAD labs & fashion show portfolio"),
                TimelineStep("Choice", "Apparel Brand / B.Des / Studio", "Join export house, pursue B.Des, or start a label"),
                TimelineStep("Growth", "Lead Designer / Founder", "Apparel exports, retail brands or creative studio")
            ),
            discoverStreamTag = "Design"
        ),

        // --- ITI TRADES ---
        ExplorePath(
            id = "iti_electrician",
            route = RouteType.ITI,
            category = "NCVT / SCVT Trade",
            title = "ITI Electrician",
            subtitle = "High-demand trade for utilities, railways, solar & wiring",
            duration = "2 Years",
            eligibility = "Pass in 10th (SSLC / CBSE) with Science & Maths.",
            lateralEntryHighlight = "Apprenticeship & Lateral Entry: Paid NAPS Apprenticeship + direct 2nd-year Diploma entry!",
            entranceExams = listOf("Karnataka DET ITI Admission", "AITT (NCVT Final)"),
            higherEducationOptions = listOf(
                "Apprenticeship (BESCOM / Railways / BHEL / HAL)",
                "Diploma in EEE (2nd Year Lateral Entry)",
                "CITS Instructor Training"
            ),
            careerOptions = listOf(
                "Licensed Wireman / Industrial Electrician",
                "Railway ALP / Technician",
                "Solar Rooftop Installer",
                "Self-Employed Electrical Contractor"
            ),
            skills = listOf(
                SkillItem("itie_1", "Domestic & Industrial Wiring", "Read schematic diagrams and wire distribution boards."),
                SkillItem("itie_2", "Motor & Transformer Repair", "Rewind single/three-phase induction motors."),
                SkillItem("itie_3", "Safety & Lockout-Tagout", "Use PPE, earthing testers, and megger safely.")
            ),
            timeline = listOf(
                TimelineStep("10th Pass", "SSLC / CBSE", "Apply on Karnataka ITI Admission Portal"),
                TimelineStep("2 Years", "ITI Electrician", "70% workshop practical + NCVT exam"),
                TimelineStep("1 Year", "NAPS Apprenticeship / Lateral", "Stipendiary training OR Diploma 2nd year"),
                TimelineStep("Growth", "Govt Tech / Contractor", "Railways, PSUs or own business")
            ),
            discoverStreamTag = "ITI"
        ),
        ExplorePath(
            id = "iti_fitter",
            route = RouteType.ITI,
            category = "NCVT / SCVT Trade",
            title = "ITI Fitter",
            subtitle = "Precision assembly, piping, CNC & defence/PSU workshops",
            duration = "2 Years",
            eligibility = "Pass in 10th (SSLC / CBSE).",
            lateralEntryHighlight = "Apprenticeship & Lateral Entry: PSU Apprenticeships (BEL/HAL/ISRO) + Diploma Mechanical lateral entry!",
            entranceExams = listOf("Karnataka DET ITI Admission", "AITT (NCVT)"),
            higherEducationOptions = listOf(
                "Apprenticeship in HAL, BEL, BEML, Indian Railways",
                "Diploma in Mechanical Engg (2nd Year Lateral Entry)"
            ),
            careerOptions = listOf(
                "Precision Mechanical Fitter",
                "CNC Machine Operator",
                "PSU / Defence Workshop Technician"
            ),
            skills = listOf(
                SkillItem("itif_1", "Vernier & Micrometer Reading", "Measure down to 0.01 mm precision."),
                SkillItem("itif_2", "Filing, Drilling & Threading", "Fabricate mating parts from blueprints."),
                SkillItem("itif_3", "Hydraulics & Pneumatics", "Assemble valves and industrial actuators.")
            ),
            timeline = listOf(
                TimelineStep("10th Pass", "SSLC / CBSE", "ITI merit admission"),
                TimelineStep("2 Years", "ITI Fitter", "Intensive workshop & blueprint reading"),
                TimelineStep("1 Year", "PSU Apprenticeship", "Earn stipend & NAC certificate"),
                TimelineStep("Growth", "Senior Technician / Dip", "Aerospace & heavy engineering")
            ),
            discoverStreamTag = "ITI"
        ),
        ExplorePath(
            id = "iti_welder",
            route = RouteType.ITI,
            category = "NCVT / SCVT Trade",
            title = "ITI Welder",
            subtitle = "Fast 1-year trade with strong domestic & global demand",
            duration = "1 Year",
            eligibility = "Pass in 8th / 10th (10th preferred for PSUs & overseas).",
            lateralEntryHighlight = "Apprenticeship & Progression: NAPS Apprenticeship + advanced TIG/MIG certification.",
            entranceExams = listOf("Karnataka DET ITI Admission", "AITT (NCVT)"),
            higherEducationOptions = listOf(
                "Apprenticeship (Shipyards, Railways, Metro Infra)",
                "ASME / 6G Pipe Welding Certification"
            ),
            careerOptions = listOf(
                "ARC / MIG / TIG Welder",
                "Structural & Pipeline Fabricator",
                "Shipbuilding & Automotive Welder"
            ),
            skills = listOf(
                SkillItem("itiw_1", "SMAW, MIG & TIG Beads", "Maintain clean penetration without slag defects."),
                SkillItem("itiw_2", "Welding Symbols & Safety", "Read fabrication drawings and use arc shields."),
                SkillItem("itiw_3", "Gas Cutting & Brazing", "Cut plate steel accurately.")
            ),
            timeline = listOf(
                TimelineStep("10th Pass", "SSLC / CBSE", "Fast 1-year trade admission"),
                TimelineStep("1 Year", "ITI Welder", "Hands-on booth training"),
                TimelineStep("1 Year", "Apprenticeship / Job", "Immediate earning or 6G specialization"),
                TimelineStep("Growth", "Certified Inspector", "Infra, energy & global projects")
            ),
            discoverStreamTag = "ITI"
        ),
        ExplorePath(
            id = "iti_copa",
            route = RouteType.ITI,
            category = "NCVT / SCVT Trade",
            title = "ITI COPA (Computer Operator & Programming Assistant)",
            subtitle = "1-year practical computing, office automation & web basics",
            duration = "1 Year",
            eligibility = "Pass in 10th (SSLC / CBSE).",
            lateralEntryHighlight = "Apprenticeship & Lateral Entry: Govt/IT Apprenticeships + Diploma CSE 2nd-year entry!",
            entranceExams = listOf("Karnataka DET ITI Admission", "AITT (NCVT)"),
            higherEducationOptions = listOf(
                "Diploma in Computer Science (2nd Year Lateral Entry)",
                "Apprenticeship in Banks, Govt Offices & IT Services"
            ),
            careerOptions = listOf(
                "Computer Operator / Data Entry Specialist",
                "IT Helpdesk Technician",
                "Junior Web & Tally Assistant"
            ),
            skills = listOf(
                SkillItem("itic_1", "Office Suite & Tally", "Create spreadsheets, invoices, and reports."),
                SkillItem("itic_2", "HTML, CSS & JavaScript", "Build clean static websites."),
                SkillItem("itic_3", "PC Troubleshooting & Cyber Hygiene", "Install OS, drivers, and secure backups.")
            ),
            timeline = listOf(
                TimelineStep("10th Pass", "SSLC / CBSE", "1-year ITI COPA seat"),
                TimelineStep("1 Year", "ITI COPA", "Lab-heavy software & web basics"),
                TimelineStep("Choice", "Apprenticeship / Dip CSE", "Office/IT role or 2nd-yr Diploma"),
                TimelineStep("Growth", "IT Support / Developer", "Tech services & e-governance")
            ),
            discoverStreamTag = "ITI"
        ),
        ExplorePath(
            id = "iti_mmv",
            route = RouteType.ITI,
            category = "NCVT / SCVT Trade",
            title = "ITI Mechanic Motor Vehicle (MMV)",
            subtitle = "Petrol, diesel & EV servicing for auto dealerships & KSRTC",
            duration = "2 Years",
            eligibility = "Pass in 10th (SSLC / CBSE) with Science & Maths.",
            lateralEntryHighlight = "Apprenticeship & Lateral Entry: KSRTC/OEM Apprenticeships + Diploma Automobile 2nd year!",
            entranceExams = listOf("Karnataka DET ITI Admission", "AITT (NCVT)"),
            higherEducationOptions = listOf(
                "Apprenticeship at KSRTC, BMTC, Tata, Toyota, Maruti",
                "Diploma in Automobile Engg (2nd Year Lateral Entry)"
            ),
            careerOptions = listOf(
                "Automotive Service Technician",
                "EV Battery & Motor Diagnostic Tech",
                "Own Multi-Brand Garage Entrepreneur"
            ),
            skills = listOf(
                SkillItem("itimmv_1", "Engine & Gearbox Servicing", "Inspect pistons, valves, clutch, and ABS brakes."),
                SkillItem("itimmv_2", "Auto Electrical & Scanning", "Test alternators, starters, and OBD scanners."),
                SkillItem("itimmv_3", "Wheel Alignment & AC", "Service suspension and cabin HVAC.")
            ),
            timeline = listOf(
                TimelineStep("10th Pass", "SSLC / CBSE", "ITI MMV admission"),
                TimelineStep("2 Years", "ITI MMV", "Live garage & engine bay training"),
                TimelineStep("1 Year", "KSRTC / OEM Apprentice", "Paid dealership or transport depot stint"),
                TimelineStep("Growth", "Master Technician", "EV specialist or garage owner")
            ),
            discoverStreamTag = "ITI"
        ),
        ExplorePath(
            id = "iti_electronics",
            route = RouteType.ITI,
            category = "NCVT / SCVT Trade",
            title = "ITI Electronics Mechanic",
            subtitle = "Consumer electronics, SMD soldering, CCTV, solar inverters & IoT",
            duration = "2 Years",
            eligibility = "Pass in 10th (SSLC / CBSE) with Science & Maths.",
            lateralEntryHighlight = "Apprenticeship & Lateral Entry: Electronics manufacturing internships + Diploma ECE 2nd year!",
            entranceExams = listOf("Karnataka DET ITI Admission", "AITT (NCVT)"),
            higherEducationOptions = listOf(
                "Diploma in ECE (2nd Year Lateral Entry)",
                "Apprenticeship at BEL, Bosch, Foxconn, Tata Electronics"
            ),
            careerOptions = listOf(
                "SMD / PCB Assembly Technician",
                "Solar Inverter & UPS Technician",
                "Appliance & Medical Equipment Tech"
            ),
            skills = listOf(
                SkillItem("itiem_1", "SMD & Through-Hole Soldering", "Rework fine-pitch ICs cleanly."),
                SkillItem("itiem_2", "Component Testing & CRO", "Check diodes, MOSFETs, and power supplies."),
                SkillItem("itiem_3", "Microcontroller & Sensor Setup", "Install CCTV, smart meters, and relays.")
            ),
            timeline = listOf(
                TimelineStep("10th Pass", "SSLC / CBSE", "ITI Electronics Mechanic admission"),
                TimelineStep("2 Years", "ITI Electronics", "Bench repair + digital circuit labs"),
                TimelineStep("1 Year", "OEM Apprenticeship", "Semiconductor/EMS factory or Diploma ECE"),
                TimelineStep("Growth", "Automation Specialist", "India's growing electronics hub")
            ),
            discoverStreamTag = "ITI"
        )
    )
}
