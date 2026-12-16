package com.example.data

enum class JobSector(val label: String) {
    GOVERNMENT("Government"),
    PRIVATE("Private")
}

enum class CareerSortOption(val label: String) {
    SALARY("Salary"),
    DEMAND("Demand"),
    GROWTH("Growth")
}

enum class SkillLevel(val label: String) {
    BEGINNER("Beginner"),
    INTERMEDIATE("Intermediate"),
    ADVANCED("Advanced")
}

data class SkillResource(
    val title: String,
    val provider: String,
    val isFree: Boolean,
    val url: String
)

data class CareerSkillDetail(
    val id: String,
    val name: String,
    val field: String,
    val interestTags: List<String>,
    val whyItMatters: String,
    val level: SkillLevel,
    val resources: List<SkillResource>,
    val projectIdeas: List<String>,
    val certifications: List<String>,
    val salaryBoostLabel: String
)

data class CareerJobProfile(
    val id: String,
    val role: String,
    val sector: JobSector,
    val field: String,
    val requiredQualification: String,
    val courseTags: List<String>,
    val goalTags: List<String>,
    val interestTags: List<String>,
    val recruitmentRoute: String,
    val entrySalaryLpa: Double,
    val midSalaryLpa: Double,
    val seniorSalaryLpa: Double,
    val salaryRangeLabel: String,
    val locationType: String,
    val growthPath: String,
    val topSkillIds: List<String>,
    val requiredExamIds: List<String>,
    val roadmapTimeline: List<TimelineStep>,
    val demandScore: Int,
    val growthScore: Int,
    val officialUrl: String,
    val source: String,
    val lastUpdated: String
)

data class NextStepRecommendation(
    val title: String,
    val description: String,
    val actionTarget: String // "EXPLORE", "CAREERS", "DISCOVER", "PLANNER", "EXAMS"
)

data class PassionBlueprint(
    val id: String,
    val title: String,
    val subtitle: String,
    val streamGuidance: String,
    val educationPath: String,
    val skillsNeeded: List<String>,
    val examIds: List<String>,
    val jobIds: List<String>,
    val interestTag: String,
    val timeline: List<TimelineStep>
)

object CareersData {
    const val SALARY_DISCLAIMER = "Indicative, varies by company, city and year"

    val skills: List<CareerSkillDetail> = listOf(
        // --- Electrical / EEE ---
        CareerSkillDetail(
            id = "skill_plc_scada",
            name = "PLC & SCADA Automation",
            field = "Electrical / EEE",
            interestTags = listOf("electrical", "mechanical", "tech"),
            whyItMatters = "Core skill for power grids, smart factories, KPTCL substations, and industrial automation companies.",
            level = SkillLevel.INTERMEDIATE,
            resources = listOf(
                SkillResource("Industrial Automation & PLC", "NPTEL (IIT Roorkee)", true, "https://nptel.ac.in/"),
                SkillResource("PLC Technician Track", "Skill India Digital", true, "https://www.skillindiadigital.gov.in/"),
                SkillResource("Siemens TIA Portal / Ladder Logic", "Siemens Learning (Paid Cert)", false, "https://www.siemens.com/")
            ),
            projectIdeas = listOf(
                "3-Phase Motor Star-Delta Starter Ladder Logic simulation",
                "Substation Fault Alarm & Load Shedding SCADA dashboard"
            ),
            certifications = listOf("NPTEL Industrial Automation", "NSDC Automation Specialist"),
            salaryBoostLabel = "+35–55% over entry technician pay"
        ),
        CareerSkillDetail(
            id = "skill_ev_battery",
            name = "EV Powertrain & Battery Systems (BMS)",
            field = "Electrical / EEE",
            interestTags = listOf("electrical", "mechanical", "tech"),
            whyItMatters = "Karnataka is India's EV hub (Bengaluru/Hosur/Tumakuru). Battery Management Systems & motor controllers pay top core salaries.",
            level = SkillLevel.INTERMEDIATE,
            resources = listOf(
                SkillResource("Electric Vehicles & Mobility", "NPTEL (IIT Delhi)", true, "https://nptel.ac.in/"),
                SkillResource("EV Service & Diagnostics", "Skill India Digital (ASDC)", true, "https://www.skillindiadigital.gov.in/"),
                SkillResource("DIY BMS & Li-ion Pack Design", "SWAYAM / Coursera (Paid Cert)", false, "https://swayam.gov.in/")
            ),
            projectIdeas = listOf(
                "Li-ion 48V Pack thermal & State-of-Charge (SoC) monitor",
                "BLDC Hub Motor speed controller bench test"
            ),
            certifications = listOf("ASDC EV Service Technician", "NPTEL Electric Vehicles"),
            salaryBoostLabel = "High demand in EV OEMs (4.5–12 LPA)"
        ),
        CareerSkillDetail(
            id = "skill_power_electronics",
            name = "Power Electronics & Drives",
            field = "Electrical / EEE",
            interestTags = listOf("electrical"),
            whyItMatters = "Essential for solar inverters, UPS, EV chargers, railway traction, and PSU GATE / KPTCL interviews.",
            level = SkillLevel.ADVANCED,
            resources = listOf(
                SkillResource("Power Electronics", "NPTEL (IIT Kharagpur)", true, "https://nptel.ac.in/"),
                SkillResource("Solar PV & Inverter Basics", "SWAYAM", true, "https://swayam.gov.in/")
            ),
            projectIdeas = listOf(
                "DC-DC Buck-Boost converter for solar MPPT",
                "Single-phase SPWM inverter simulation"
            ),
            certifications = listOf("NPTEL Power Electronics Elite"),
            salaryBoostLabel = "Strong PSU & R&D edge"
        ),
        CareerSkillDetail(
            id = "skill_matlab",
            name = "MATLAB & Simulink Modelling",
            field = "Electrical / EEE",
            interestTags = listOf("electrical", "mechanical", "tech"),
            whyItMatters = "Standard simulation environment for control systems, EV motors, power grids, and ISRO/DRDO R&D.",
            level = SkillLevel.INTERMEDIATE,
            resources = listOf(
                SkillResource("MATLAB & Simulink Onramp", "MathWorks Official", true, "https://matlabacademy.mathworks.com/"),
                SkillResource("Control Systems Simulation", "NPTEL", true, "https://nptel.ac.in/")
            ),
            projectIdeas = listOf(
                "Simulink model of regenerative braking in a 2-wheeler EV",
                "PID speed controller tuning for DC motor"
            ),
            certifications = listOf("MathWorks MATLAB Onramp Certificate"),
            salaryBoostLabel = "R&D & Core Design role multiplier"
        ),
        CareerSkillDetail(
            id = "skill_embedded_c",
            name = "Embedded C & Microcontrollers",
            field = "Electrical / EEE",
            interestTags = listOf("electrical", "tech"),
            whyItMatters = "Bridges hardware and firmware across IoT smart meters, EV ECUs, robotics, and medical devices.",
            level = SkillLevel.INTERMEDIATE,
            resources = listOf(
                SkillResource("Embedded Systems Design", "NPTEL (IIT Kharagpur)", true, "https://nptel.ac.in/"),
                SkillResource("STM32 / Arduino C Reference", "Official Docs", true, "https://docs.arduino.cc/")
            ),
            projectIdeas = listOf(
                "Smart Energy Meter with overload cutoff on ESP32/STM32",
                "CAN-bus sensor logger for battery temperature"
            ),
            certifications = listOf("NPTEL Embedded Systems"),
            salaryBoostLabel = "Unlocks 5–15 LPA Embedded firmware roles"
        ),
        CareerSkillDetail(
            id = "skill_autocad_electrical",
            name = "AutoCAD Electrical & Panel Wiring",
            field = "Electrical / EEE",
            interestTags = listOf("electrical", "design", "mechanical"),
            whyItMatters = "Every electrical contractor, panel builder, and EPC firm needs engineers who can draw SLDs and control schematics.",
            level = SkillLevel.BEGINNER,
            resources = listOf(
                SkillResource("Electrical CAD Basics", "Skill India Digital", true, "https://www.skillindiadigital.gov.in/"),
                SkillResource("AutoCAD Electrical Essential Training", "Autodesk Learning", true, "https://www.autodesk.com/learn")
            ),
            projectIdeas = listOf(
                "Complete Single Line Diagram (SLD) for a 3-floor commercial building",
                "Control panel BOM & terminal block wiring layout"
            ),
            certifications = listOf("Autodesk Certified User"),
            salaryBoostLabel = "Fast Diploma/ITI job readiness"
        ),

        // --- Software, Data & AI ---
        CareerSkillDetail(
            id = "skill_dsa",
            name = "Data Structures & Algorithms (DSA)",
            field = "Software & AI",
            interestTags = listOf("tech"),
            whyItMatters = "Primary screening filter for high-paying product engineering roles (8–28+ LPA) and coding rounds.",
            level = SkillLevel.INTERMEDIATE,
            resources = listOf(
                SkillResource("Programming, DSA using Python", "NPTEL (CMI)", true, "https://nptel.ac.in/"),
                SkillResource("Algorithms & Problem Solving", "Khan Academy", true, "https://www.khanacademy.org/")
            ),
            projectIdeas = listOf(
                "Solve 150 curated Arrays, Trees, Graphs & DP problems",
                "Build a Karnataka college shortest-path route finder"
            ),
            certifications = listOf("NPTEL Programming & DSA"),
            salaryBoostLabel = "2x–3x jump from service to product SDE"
        ),
        CareerSkillDetail(
            id = "skill_fullstack_web",
            name = "Full-Stack Web & TypeScript",
            field = "Software & AI",
            interestTags = listOf("tech", "design"),
            whyItMatters = "Builds real portfolio apps and qualifies you for startups, SaaS companies, and freelance projects.",
            level = SkillLevel.BEGINNER,
            resources = listOf(
                SkillResource("MDN Web Docs & TypeScript Handbook", "MDN / Microsoft", true, "https://developer.mozilla.org/"),
                SkillResource("Modern Web Application Development", "NPTEL / IIT Madras", true, "https://nptel.ac.in/")
            ),
            projectIdeas = listOf(
                "Deploy a local Kannada-English study flashcard web app",
                "Build a REST API + PostgreSQL/Firestore tracker"
            ),
            certifications = listOf("NPTEL Modern App Dev"),
            salaryBoostLabel = "Direct startup & IT employability"
        ),
        CareerSkillDetail(
            id = "skill_cloud_devops",
            name = "Cloud, Linux & DevOps",
            field = "Software & AI",
            interestTags = listOf("tech"),
            whyItMatters = "Modern software runs on cloud containers, CI/CD, and Linux servers. Strong demand across Bengaluru MNCs.",
            level = SkillLevel.INTERMEDIATE,
            resources = listOf(
                SkillResource("Cloud Computing", "NPTEL (IIT Kharagpur)", true, "https://nptel.ac.in/"),
                SkillResource("Google Cloud Skills Boost Free Tier", "Google Cloud", true, "https://www.cloudskillsboost.google/")
            ),
            projectIdeas = listOf(
                "Dockerize a backend service with automated GitHub Actions CI",
                "Set up monitoring & zero-downtime deployment"
            ),
            certifications = listOf("AWS Cloud Practitioner / Google Associate Cloud Engineer"),
            salaryBoostLabel = "High growth into SRE / Cloud Architect"
        ),
        CareerSkillDetail(
            id = "skill_data_ai",
            name = "Python, SQL & Applied AI",
            field = "Software & AI",
            interestTags = listOf("tech", "finance"),
            whyItMatters = "Powers data analyst, ML engineer, and AI automation jobs across tech, healthcare, and banking.",
            level = SkillLevel.INTERMEDIATE,
            resources = listOf(
                SkillResource("Data Science for Engineers", "NPTEL (IIT Madras)", true, "https://nptel.ac.in/"),
                SkillResource("Python for Data Analysis", "SWAYAM", true, "https://swayam.gov.in/")
            ),
            projectIdeas = listOf(
                "Analyze Karnataka CET cut-off trends with Python & pandas",
                "Build a SQL-backed scholarship eligibility dashboard"
            ),
            certifications = listOf("NPTEL Data Science for Engineers"),
            salaryBoostLabel = "6–22 LPA data & AI roles"
        ),

        // --- Mechanical / Core / ITI ---
        CareerSkillDetail(
            id = "skill_cad_solidworks",
            name = "3D CAD (SolidWorks / Fusion) & GD&T",
            field = "Mechanical & Core",
            interestTags = listOf("mechanical", "design"),
            whyItMatters = "Mandatory skill for automotive, aerospace (HAL/BEL), manufacturing, and product design firms.",
            level = SkillLevel.INTERMEDIATE,
            resources = listOf(
                SkillResource("CAD / CAM Manufacturing", "NPTEL", true, "https://nptel.ac.in/"),
                SkillResource("Mechanical Draughtsman", "Skill India Digital", true, "https://www.skillindiadigital.gov.in/")
            ),
            projectIdeas = listOf(
                "Model & assemble a 2-stage spur gearbox with GD&T drawings",
                "Design a lightweight EV battery enclosure bracket"
            ),
            certifications = listOf("CSWA SolidWorks Associate"),
            salaryBoostLabel = "Essential for 4–10 LPA core design roles"
        ),
        CareerSkillDetail(
            id = "skill_cnc_automation",
            name = "CNC Machining & Shopfloor Quality",
            field = "Mechanical & Core",
            interestTags = listOf("mechanical"),
            whyItMatters = "Peenya, Bidadi, Hosur, and Belagavi manufacturing clusters actively hire Diploma/ITI talent with CNC skills.",
            level = SkillLevel.BEGINNER,
            resources = listOf(
                SkillResource("CNC Operator & Turning", "Skill India Digital (GTTC)", true, "https://www.skillindiadigital.gov.in/"),
                SkillResource("Six Sigma & Quality Control", "NPTEL", true, "https://nptel.ac.in/")
            ),
            projectIdeas = listOf(
                "Write G-code / M-code program for precision stepped shaft",
                "Create a Kaizen quality inspection sheet"
            ),
            certifications = listOf("GTTC CNC Turning & Milling"),
            salaryBoostLabel = "Fast placement in Tier-1 auto suppliers"
        ),
        CareerSkillDetail(
            id = "skill_hv_safety",
            name = "Industrial & High-Voltage Safety + Wiring",
            field = "Mechanical & Core",
            interestTags = listOf("electrical", "mechanical"),
            whyItMatters = "Required for ITI Electrician, Railways Technician, ESCOM linemen, and EV service bays.",
            level = SkillLevel.BEGINNER,
            resources = listOf(
                SkillResource("Electrician & Wireman NSQF", "Skill India Digital / Bharat Skills", true, "https://bharatskills.gov.in/"),
                SkillResource("Electrical Safety Standards", "NPTEL", true, "https://nptel.ac.in/")
            ),
            projectIdeas = listOf(
                "Earth resistance testing & MCB/RCCB fault protection rig",
                "Domestic + 3-phase workshop wiring diagram"
            ),
            certifications = listOf("Wireman / Lineman Govt License"),
            salaryBoostLabel = "Unlocks Govt ESCOM & Railway technician jobs"
        ),

        // --- Commerce, Finance & Medical ---
        CareerSkillDetail(
            id = "skill_excel_finance",
            name = "Advanced Excel, Accounting & Financial Modelling",
            field = "Commerce & Finance",
            interestTags = listOf("finance", "business"),
            whyItMatters = "Must-have for CA articleship, banking PO, FinTech analysts, and corporate finance.",
            level = SkillLevel.BEGINNER,
            resources = listOf(
                SkillResource("Financial Accounting & Analysis", "SWAYAM (IIM Bangalore)", true, "https://swayam.gov.in/"),
                SkillResource("Corporate Finance", "NPTEL", true, "https://nptel.ac.in/")
            ),
            projectIdeas = listOf(
                "3-statement financial model & ratio dashboard in Excel",
                "Personal tax & SIP return calculator workbook"
            ),
            certifications = listOf("SWAYAM Accounting & Finance"),
            salaryBoostLabel = "High demand across banking & Big-4"
        ),
        CareerSkillDetail(
            id = "skill_tally_gst",
            name = "Tally Prime, GST & Compliance",
            field = "Commerce & Finance",
            interestTags = listOf("finance", "business"),
            whyItMatters = "Every MSME, CA firm, and retail business in Karnataka hires commerce students skilled in GST & Tally.",
            level = SkillLevel.BEGINNER,
            resources = listOf(
                SkillResource("GST & Accounting Technician", "Skill India Digital", true, "https://www.skillindiadigital.gov.in/"),
                SkillResource("ICAI Commerce Study Material", "ICAI Official", true, "https://www.icai.org/")
            ),
            projectIdeas = listOf(
                "Simulate monthly GSTR-1 & GSTR-3B reconciliation ledger",
                "Small business inventory + payroll register in Tally"
            ),
            certifications = listOf("Tally Essential Certification"),
            salaryBoostLabel = "Immediate part-time / job readiness"
        ),
        CareerSkillDetail(
            id = "skill_clinical_research",
            name = "Clinical Data & Medical Terminology",
            field = "Healthcare & Science",
            interestTags = listOf("medical", "teaching"),
            whyItMatters = "Useful for MBBS, Allied Health, Pharmacy, and Bengaluru clinical research/biotech companies.",
            level = SkillLevel.BEGINNER,
            resources = listOf(
                SkillResource("Health Research Fundamentals", "NPTEL / ICMR-NIE", true, "https://nptel.ac.in/"),
                SkillResource("Biology & Organic Chemistry", "Khan Academy", true, "https://www.khanacademy.org/")
            ),
            projectIdeas = listOf(
                "Summarize 5 ICMR public health case studies",
                "Create a drug-interaction & dosage reference chart"
            ),
            certifications = listOf("ICMR-NIE NPTEL Health Research"),
            salaryBoostLabel = "Boosts NEET + Biotech career paths"
        ),

        // --- Soft Skills & Competitive Prep ---
        CareerSkillDetail(
            id = "skill_communication",
            name = "English & Technical Communication",
            field = "Soft Skills",
            interestTags = listOf("tech", "electrical", "mechanical", "medical", "finance", "teaching", "defence", "design", "business", "others"),
            whyItMatters = "Clear speaking and writing decide SSB interviews, campus placements, client calls, and promotions.",
            level = SkillLevel.BEGINNER,
            resources = listOf(
                SkillResource("Developing Soft Skills & Personality", "NPTEL (IIT Kanpur)", true, "https://nptel.ac.in/"),
                SkillResource("English Communication Skills", "SWAYAM", true, "https://swayam.gov.in/")
            ),
            projectIdeas = listOf(
                "Deliver one 3-minute technical explainer talk weekly",
                "Write a crisp 1-page project case study"
            ),
            certifications = listOf("NPTEL Soft Skills"),
            salaryBoostLabel = "Improves interview conversion by 2x"
        ),
        CareerSkillDetail(
            id = "skill_aptitude",
            name = "Quantitative Aptitude & Reasoning",
            field = "Soft Skills",
            interestTags = listOf("tech", "electrical", "mechanical", "finance", "defence", "business", "others"),
            whyItMatters = "Mandatory Gate 1 for RRB JE, SSC CGL/JE, IBPS PO, KPTCL, NDA GAT, and IT campus placement tests.",
            level = SkillLevel.BEGINNER,
            resources = listOf(
                SkillResource("Quantitative Aptitude & Logic", "Khan Academy / SWAYAM", true, "https://www.khanacademy.org/"),
                SkillResource("UPSC / SSC Official Previous Papers", "UPSC / SSC Portals", true, "https://ssc.gov.in/")
            ),
            projectIdeas = listOf(
                "Complete 20 timed 30-minute Quant & DI mock sets",
                "Maintain an error-log notebook of shortcut formulas"
            ),
            certifications = listOf("Mock Percentile >= 85%"),
            salaryBoostLabel = "Unlocks Govt & Corporate written tests"
        ),
        CareerSkillDetail(
            id = "skill_interview_prep",
            name = "Resume, Portfolio & Mock Interviews",
            field = "Soft Skills",
            interestTags = listOf("tech", "electrical", "mechanical", "medical", "finance", "teaching", "defence", "design", "business", "others"),
            whyItMatters = "Turns technical skills into real job offers with structured STAR answers and clean GitHub/project proof.",
            level = SkillLevel.INTERMEDIATE,
            resources = listOf(
                SkillResource("Employability & Interview Readiness", "Skill India Digital", true, "https://www.skillindiadigital.gov.in/"),
                SkillResource("Enhancing Soft Skills & Interview", "NPTEL", true, "https://nptel.ac.in/")
            ),
            projectIdeas = listOf(
                "Build a 1-page ATS-friendly resume with 2 quantified projects",
                "Record 3 mock HR + technical interviews with feedback"
            ),
            certifications = listOf("Skill India Employability Badge"),
            salaryBoostLabel = "Higher initial CTC negotiation"
        ),

        // --- Public Service, Police, Forest & Law ---
        CareerSkillDetail(
            id = "skill_law_polity_ethics",
            name = "Indian Constitution, BNS Law & Administrative Ethics",
            field = "Public Service & Law",
            interestTags = listOf("defence", "others", "teaching"),
            whyItMatters = "Backbone of UPSC IAS/IPS, KPSC KAS, Police PSI, CLAT Law & Judiciary interviews.",
            level = SkillLevel.BEGINNER,
            resources = listOf(
                SkillResource("Constitutional Law & Indian Polity", "SWAYAM / NPTEL", true, "https://swayam.gov.in/"),
                SkillResource("NCERT Political Science (Class 9–12)", "NCERT Official", true, "https://ncert.nic.in/")
            ),
            projectIdeas = listOf(
                "Summarize 15 landmark Supreme Court & Constitutional Articles",
                "Write weekly 250-word ethical case study notes"
            ),
            certifications = listOf("SWAYAM Constitutional Studies"),
            salaryBoostLabel = "Core edge for IAS, IPS, PSI & Legal careers"
        ),
        CareerSkillDetail(
            id = "skill_physical_endurance",
            name = "Physical Endurance, Running & Drill Discipline",
            field = "Uniformed & Field Services",
            interestTags = listOf("defence", "others"),
            whyItMatters = "Mandatory qualifying stage for Police PSI/PC (1600m run), Forest RFO (25 km walk), CAPF & NDA.",
            level = SkillLevel.BEGINNER,
            resources = listOf(
                SkillResource("Fit India Youth Fitness Protocols", "Fit India / SAI", true, "https://fitindia.gov.in/"),
                SkillResource("KSP Physical Endurance Standards", "Karnataka State Police", true, "https://ksp.karnataka.gov.in/")
            ),
            projectIdeas = listOf(
                "Build up to 1600m run under 6m 30s + 10 pushups/pullups",
                "Track 4-hour brisk endurance walk stamina monthly"
            ),
            certifications = listOf("NCC 'B'/'C' Certificate or PET Benchmark"),
            salaryBoostLabel = "Clears PET/PST disqualifier hurdle"
        ),
        CareerSkillDetail(
            id = "skill_ecology_forestry",
            name = "Wildlife Ecology, Conservation & GIS Mapping",
            field = "Forestry & Environment",
            interestTags = listOf("medical", "others", "defence"),
            whyItMatters = "Key domain knowledge for UPSC Forest Service (IFoS), KPSC ACF/RFO, and environmental R&D.",
            level = SkillLevel.INTERMEDIATE,
            resources = listOf(
                SkillResource("Wildlife Ecology & Conservation", "NPTEL (IIT Madras)", true, "https://nptel.ac.in/"),
                SkillResource("Remote Sensing & GIS Basics", "IIRS / ISRO Outreach", true, "https://www.iirs.gov.in/")
            ),
            projectIdeas = listOf(
                "Map local Karnataka Western Ghats biodiversity & forest corridors in QGIS",
                "Read Forest Survey of India (ISFR) state report summary"
            ),
            certifications = listOf("IIRS-ISRO GIS Certificate", "NPTEL Wildlife Ecology"),
            salaryBoostLabel = "Strong IFoS / RFO & Green Economy edge"
        ),

        // --- Fashion & Creative Design ---
        CareerSkillDetail(
            id = "skill_fashion_sketching",
            name = "Fashion Illustration, Draping & Pattern Making",
            field = "Fashion & Design",
            interestTags = listOf("design", "business"),
            whyItMatters = "Core creative foundation for NIFT/NID entrance (CAT), apparel studios, and launching your own label.",
            level = SkillLevel.BEGINNER,
            resources = listOf(
                SkillResource("Apparel Design & Pattern Making", "Skill India Digital (AMHSSC)", true, "https://www.skillindiadigital.gov.in/"),
                SkillResource("Design & Visual Composition", "NPTEL / IIT Bombay", true, "https://nptel.ac.in/")
            ),
            projectIdeas = listOf(
                "Sketch a 6-outfit seasonal capsule collection inspired by Ilkal / Mysore Silk",
                "Draft & stitch one tailored garment from your own paper pattern"
            ),
            certifications = listOf("AMHSSC Apparel Designer", "NIFT/NID Portfolio"),
            salaryBoostLabel = "Essential for ₹4–18L+ Design & Studio roles"
        ),
        CareerSkillDetail(
            id = "skill_fashion_cad_textiles",
            name = "Apparel CAD, Textile Science & Merchandising",
            field = "Fashion & Design",
            interestTags = listOf("design", "business"),
            whyItMatters = "Bridges creative fashion with garment production, export houses, sustainable fabrics & e-commerce pricing.",
            level = SkillLevel.INTERMEDIATE,
            resources = listOf(
                SkillResource("Textile Science & Dyeing Basics", "NPTEL (IIT Delhi)", true, "https://nptel.ac.in/"),
                SkillResource("Fashion Merchandising & Retail", "SWAYAM", true, "https://swayam.gov.in/")
            ),
            projectIdeas = listOf(
                "Build a digital lookbook + tech-pack cost sheet for 3 garments",
                "Compare cotton, linen, handloom & recycled polyester drape"
            ),
            certifications = listOf("NPTEL Textile Engineering"),
            salaryBoostLabel = "Unlocks Apparel Export & Brand Lead jobs"
        ),

        // --- Business, Entrepreneurship & Teaching ---
        CareerSkillDetail(
            id = "skill_business_economics",
            name = "Business Planning, Unit Economics & Digital Sales",
            field = "Business & Entrepreneurship",
            interestTags = listOf("business", "finance"),
            whyItMatters = "Turns an idea or family shop into a profitable venture using pricing, margin math, and online acquisition.",
            level = SkillLevel.BEGINNER,
            resources = listOf(
                SkillResource("Entrepreneurship Essentials", "NPTEL (IIT Kharagpur)", true, "https://nptel.ac.in/"),
                SkillResource("Startup India Learning Program", "Startup India / Invest India", true, "https://www.startupindia.gov.in/")
            ),
            projectIdeas = listOf(
                "Create a 1-page Lean Canvas & break-even sheet for a local product",
                "Run a ₹500 micro-experiment selling a craft, digital template, or campus service"
            ),
            certifications = listOf("Startup India Learning Certificate"),
            salaryBoostLabel = "Prevents early losses & enables scaling"
        ),
        CareerSkillDetail(
            id = "skill_msme_operations",
            name = "Customer Discovery, Negotiation & MSME Compliance",
            field = "Business & Entrepreneurship",
            interestTags = listOf("business", "finance"),
            whyItMatters = "Covers Udyam registration, Mudra/Elevate funding, supplier negotiation, and customer retention.",
            level = SkillLevel.INTERMEDIATE,
            resources = listOf(
                SkillResource("MSME & Udyam Registration Guide", "Ministry of MSME", true, "https://udyamregistration.gov.in/"),
                SkillResource("Strategic Marketing & Sales", "SWAYAM (IIMB)", true, "https://swayam.gov.in/")
            ),
            projectIdeas = listOf(
                "Interview 10 potential customers before building any product",
                "Draft a pitch deck for Karnataka Elevate / PMEGP grant"
            ),
            certifications = listOf("SWAYAM IIMB Entrepreneurship"),
            salaryBoostLabel = "High founder & business growth readiness"
        ),
        CareerSkillDetail(
            id = "skill_pedagogy_research",
            name = "Pedagogy, Curriculum Design & Academic Research",
            field = "Teaching & Academia",
            interestTags = listOf("teaching", "others"),
            whyItMatters = "Equips School Teachers (KTET/CTET) and College Professors (UGC-NET/Ph.D.) to teach clearly and publish papers.",
            level = SkillLevel.INTERMEDIATE,
            resources = listOf(
                SkillResource("Educational Technology & Pedagogy", "SWAYAM / NCERT", true, "https://swayam.gov.in/"),
                SkillResource("Research Methodology & Ethics", "NPTEL", true, "https://nptel.ac.in/")
            ),
            projectIdeas = listOf(
                "Teach a 15-minute concept class using visual slides & formative quiz",
                "Write a 1,500-word literature review in your core subject"
            ),
            certifications = listOf("UGC-NET / KSET / KTET Qualification"),
            salaryBoostLabel = "Qualifies for ₹6–22L Govt Teaching & Professor scales"
        )
    )

    val jobs: List<CareerJobProfile> = listOf(
        // === GOVERNMENT JOBS ===
        CareerJobProfile(
            id = "kptcl_ae_je",
            role = "KPTCL / ESCOM Assistant & Junior Engineer",
            sector = JobSector.GOVERNMENT,
            field = "Electrical / Power Grid",
            requiredQualification = "Diploma EEE (JE) or B.E./B.Tech EEE (AE)",
            courseTags = listOf("Diploma EEE", "BE EEE", "Diploma ECE", "Electrical"),
            goalTags = listOf("GOVERNMENT_JOB", "EARLY_JOB", "HIGHER_STUDIES"),
            interestTags = listOf("electrical"),
            recruitmentRoute = "KEA Written Exam (KPTCL / BESCOM / HESCOM / MESCOM)",
            entrySalaryLpa = 5.2,
            midSalaryLpa = 8.4,
            seniorSalaryLpa = 13.5,
            salaryRangeLabel = "Entry ₹4.8–5.8L • Mid ₹8–10L • Senior ₹12–16L/yr",
            locationType = "Karnataka Districts & Substations",
            growthPath = "Junior Engineer (JE) → Assistant Engineer (AE) → AEE → Executive Engineer",
            topSkillIds = listOf("skill_power_electronics", "skill_plc_scada", "skill_autocad_electrical", "skill_aptitude"),
            requiredExamIds = listOf("dcet", "kpsc_exam"),
            roadmapTimeline = listOf(
                TimelineStep("Diploma / BE", "EEE / Electrical", "Complete Diploma EEE (JE) or BE EEE via DCET/KCET (AE)"),
                TimelineStep("Prep", "Core + Aptitude", "Master Power Systems, Machines, Protection & KEA papers"),
                TimelineStep("Exam", "KPTCL / ESCOM Notice", "Apply on KEA portal & clear single-paper technical test"),
                TimelineStep("Career", "JE / AE -> EE", "Permanent Karnataka State Power Utility posting")
            ),
            demandScore = 92,
            growthScore = 84,
            officialUrl = "https://kptcl.karnataka.gov.in/",
            source = "KPTCL / KEA Official Notifications",
            lastUpdated = "2026-02"
        ),
        CareerJobProfile(
            id = "rrb_je",
            role = "Indian Railways Junior Engineer (RRB JE)",
            sector = JobSector.GOVERNMENT,
            field = "Railways Engineering",
            requiredQualification = "3-Yr Diploma or B.E./B.Tech (Mech, Civil, EEE, ECE, IT)",
            courseTags = listOf("Diploma", "BE", "EEE", "Mechanical", "Civil", "ECE", "CSE"),
            goalTags = listOf("GOVERNMENT_JOB", "EARLY_JOB"),
            interestTags = listOf("electrical", "mechanical", "tech"),
            recruitmentRoute = "RRB JE CBT-1 + CBT-2 + Document Verification",
            entrySalaryLpa = 5.8,
            midSalaryLpa = 8.5,
            seniorSalaryLpa = 13.0,
            salaryRangeLabel = "Entry ₹5.5–6.2L • Mid ₹8–10L • Senior ₹12–15L/yr (7th CPC)",
            locationType = "Pan-India Railway Divisions (incl. SWR Bengaluru/Hubballi)",
            growthPath = "Junior Engineer → Senior Section Engineer (SSE) → Assistant Divisional Engineer",
            topSkillIds = listOf("skill_aptitude", "skill_plc_scada", "skill_cad_solidworks", "skill_communication"),
            requiredExamIds = listOf("rrb_je_exam", "dcet"),
            roadmapTimeline = listOf(
                TimelineStep("3 Years", "Polytechnic Diploma / B.E.", "Finish core branch with 60%+ understanding"),
                TimelineStep("4–6 Mos", "CBT-1 & CBT-2 Prep", "Maths, General Science, Reasoning & Technical Core"),
                TimelineStep("Selection", "RRB JE Merit", "Clear CBT-1, CBT-2 & medical fitness"),
                TimelineStep("Growth", "JE -> SSE -> Group B Officer", "Railway quarters, medical & pension benefits")
            ),
            demandScore = 95,
            growthScore = 86,
            officialUrl = "https://www.rrbbnc.gov.in/",
            source = "RRB Bengaluru / Ministry of Railways CEN",
            lastUpdated = "2026-02"
        ),
        CareerJobProfile(
            id = "ssc_je",
            role = "SSC Junior Engineer (CPWD / MES / BRO)",
            sector = JobSector.GOVERNMENT,
            field = "Central Govt Infrastructure",
            requiredQualification = "Diploma or B.E./B.Tech (Civil, Mechanical, Electrical)",
            courseTags = listOf("Diploma", "BE", "Civil", "Mechanical", "EEE"),
            goalTags = listOf("GOVERNMENT_JOB", "EARLY_JOB"),
            interestTags = listOf("mechanical", "electrical"),
            recruitmentRoute = "SSC JE Paper-I + Paper-II (CBT)",
            entrySalaryLpa = 5.6,
            midSalaryLpa = 8.2,
            seniorSalaryLpa = 12.8,
            salaryRangeLabel = "Entry ₹5.2–6.0L • Mid ₹8–9.5L • Senior ₹12–14L/yr",
            locationType = "Central Govt Offices Across India",
            growthPath = "Junior Engineer → Assistant Engineer → Executive Engineer",
            topSkillIds = listOf("skill_aptitude", "skill_autocad_electrical", "skill_cad_solidworks"),
            requiredExamIds = listOf("ssc_cgl_je"),
            roadmapTimeline = listOf(
                TimelineStep("Qualification", "Diploma / BE", "Civil, Electrical, or Mechanical"),
                TimelineStep("Exam Prep", "Paper I & II", "Reasoning + GK + Objective Engineering"),
                TimelineStep("Posting", "CPWD / MES", "Central Pay Level-6 gazetted track")
            ),
            demandScore = 90,
            growthScore = 82,
            officialUrl = "https://ssc.gov.in/",
            source = "Staff Selection Commission Official Portal",
            lastUpdated = "2026-02"
        ),
        CareerJobProfile(
            id = "psu_gate",
            role = "PSU Executive Trainee via GATE (NTPC / PGCIL / BHEL / HAL)",
            sector = JobSector.GOVERNMENT,
            field = "Maharatna & Navratna PSUs",
            requiredQualification = "B.E. / B.Tech (via PUC+KCET/JEE or Diploma+DCET)",
            courseTags = listOf("BE", "EEE", "Mechanical", "ECE", "CSE", "Civil", "Diploma"),
            goalTags = listOf("GOVERNMENT_JOB", "HIGHER_STUDIES"),
            interestTags = listOf("electrical", "mechanical", "tech"),
            recruitmentRoute = "GATE Score + PSU Group Discussion & Interview",
            entrySalaryLpa = 12.5,
            midSalaryLpa = 19.0,
            seniorSalaryLpa = 30.0,
            salaryRangeLabel = "Entry ₹11–16L • Mid ₹18–24L • Senior ₹28–38L/yr (CTC)",
            locationType = "Plants & HQ across India (HAL/BEL in Bengaluru)",
            growthPath = "Engineer Trainee → Senior Engineer → Manager → General Manager",
            topSkillIds = listOf("skill_power_electronics", "skill_matlab", "skill_communication", "skill_interview_prep"),
            requiredExamIds = listOf("gate", "kcet", "dcet"),
            roadmapTimeline = listOf(
                TimelineStep("Degree", "B.E. / B.Tech", "Via PUC + KCET/JEE or Diploma + DCET"),
                TimelineStep("Final Yr", "GATE Top 1000 Rank", "Focused core syllabus & test series"),
                TimelineStep("Interview", "PSU Shortlist", "Technical panel + HR interview"),
                TimelineStep("Career", "PSU Officer", "High base pay, township housing & perks")
            ),
            demandScore = 88,
            growthScore = 91,
            officialUrl = "https://gate2026.iitg.ac.in/",
            source = "GATE & Maharatna PSU Recruitment Notices",
            lastUpdated = "2026-02"
        ),
        CareerJobProfile(
            id = "isro_drdo_tech",
            role = "ISRO / DRDO Technical Assistant & Scientist",
            sector = JobSector.GOVERNMENT,
            field = "Space & Defence R&D",
            requiredQualification = "First-Class Diploma (Technical Asst) or B.E./B.Tech (Scientist/Engg)",
            courseTags = listOf("Diploma", "BE", "EEE", "ECE", "Mechanical", "CSE", "Science"),
            goalTags = listOf("GOVERNMENT_JOB", "HIGHER_STUDIES"),
            interestTags = listOf("electrical", "mechanical", "tech", "defence"),
            recruitmentRoute = "ISRO ICRB / DRDO CEPTAM Written Test + Skill Test",
            entrySalaryLpa = 7.5,
            midSalaryLpa = 12.5,
            seniorSalaryLpa = 22.0,
            salaryRangeLabel = "Entry ₹6.8–10L • Mid ₹11–15L • Senior ₹20–26L/yr",
            locationType = "Bengaluru (ISAC/URSC), Sriharikota, Hyderabad",
            growthPath = "Technical Assistant → Engineer-SC → Scientist-SD/SE/SG",
            topSkillIds = listOf("skill_embedded_c", "skill_matlab", "skill_cad_solidworks", "skill_power_electronics"),
            requiredExamIds = listOf("gate", "dcet"),
            roadmapTimeline = listOf(
                TimelineStep("Diploma / BE", "65%+ First Class", "Strong fundamentals in Electronics, Mech, or CS"),
                TimelineStep("Exam", "ICRB / CEPTAM", "Clear objective core test + practical skill test"),
                TimelineStep("R&D", "Space / Defence Labs", "Work on satellites, avionics & propulsion")
            ),
            demandScore = 86,
            growthScore = 90,
            officialUrl = "https://www.isro.gov.in/Careers.html",
            source = "ISRO ICRB & DRDO CEPTAM Notifications",
            lastUpdated = "2026-02"
        ),
        CareerJobProfile(
            id = "bhel_artisan_supervisor",
            role = "BHEL / BEL Artisan & Supervisor Trainee",
            sector = JobSector.GOVERNMENT,
            field = "Public Sector Manufacturing",
            requiredQualification = "ITI (Electrician/Fitter/Welder/Machinist) + NAC, or Diploma",
            courseTags = listOf("ITI", "Diploma", "Electrician", "Fitter", "Welder", "Mechanical"),
            goalTags = listOf("GOVERNMENT_JOB", "EARLY_JOB"),
            interestTags = listOf("mechanical", "electrical"),
            recruitmentRoute = "Written Test + Trade/Skill Assessment",
            entrySalaryLpa = 4.2,
            midSalaryLpa = 6.8,
            seniorSalaryLpa = 10.5,
            salaryRangeLabel = "Entry ₹3.8–4.8L • Mid ₹6–8L • Senior ₹9–12L/yr",
            locationType = "Bengaluru (BHEL/BEL), Trichy, Bhopal, Hyderabad",
            growthPath = "Artisan / Apprentice → Senior Technician → Supervisor → Officer",
            topSkillIds = listOf("skill_hv_safety", "skill_cnc_automation", "skill_plc_scada"),
            requiredExamIds = listOf("rrb_je_exam"),
            roadmapTimeline = listOf(
                TimelineStep("1–2 Years", "ITI Trade + NAC", "Complete NCVT trade + 1-yr NAPS apprenticeship"),
                TimelineStep("Test", "PSU Trade Exam", "Technical trade MCQs + reasoning"),
                TimelineStep("Growth", "Permanent PSU Technician", "Job security + medical + housing perks")
            ),
            demandScore = 85,
            growthScore = 78,
            officialUrl = "https://careers.bhel.in/",
            source = "BHEL / BEL Official Careers Portal",
            lastUpdated = "2026-02"
        ),
        CareerJobProfile(
            id = "rrb_alp_tech",
            role = "Indian Railways ALP & Technician (ITI Level)",
            sector = JobSector.GOVERNMENT,
            field = "Railways Operations & Maintenance",
            requiredQualification = "10th + ITI (Electrician, Fitter, MMV, Electronics, Welder) or Diploma",
            courseTags = listOf("ITI", "Electrician", "Fitter", "MMV", "Electronics", "Welder", "Diploma"),
            goalTags = listOf("GOVERNMENT_JOB", "EARLY_JOB"),
            interestTags = listOf("electrical", "mechanical"),
            recruitmentRoute = "RRB CBT-1 + CBT-2 + CBAT (for ALP)",
            entrySalaryLpa = 4.5,
            midSalaryLpa = 7.2,
            seniorSalaryLpa = 11.5,
            salaryRangeLabel = "Entry ₹4.0–5.2L • Mid ₹6.5–8.5L • Senior ₹10–13L/yr",
            locationType = "Pan-India Railway Zones",
            growthPath = "Technician Gr-III / ALP → Senior Technician / Loco Pilot → Chief Loco Inspector",
            topSkillIds = listOf("skill_hv_safety", "skill_aptitude", "skill_cnc_automation"),
            requiredExamIds = listOf("rrb_je_exam"),
            roadmapTimeline = listOf(
                TimelineStep("ITI 1–2 Yrs", "NCVT Trade", "Pass ITI Electrician / Fitter / MMV / Electronics"),
                TimelineStep("Apprenticeship", "Railway NAPS", "1-year Railway workshop apprenticeship gives 20% quota edge"),
                TimelineStep("Exam", "RRB ALP / Tech CBT", "Clear CBT + medical A1/B1 standard")
            ),
            demandScore = 96,
            growthScore = 82,
            officialUrl = "https://indianrailways.gov.in/",
            source = "Ministry of Railways RRB CEN",
            lastUpdated = "2026-02"
        ),
        CareerJobProfile(
            id = "nda_officer",
            role = "Armed Forces Officer via NDA (Army / Navy / Air Force)",
            sector = JobSector.GOVERNMENT,
            field = "Defence Services",
            requiredQualification = "2nd PUC / Class 12 (PCM mandatory for Air Force & Navy)",
            courseTags = listOf("PUC Science", "PCMB", "PCMC", "PCME", "PUC Commerce", "PUC Arts"),
            goalTags = listOf("GOVERNMENT_JOB", "HIGHER_STUDIES"),
            interestTags = listOf("defence", "tech", "mechanical"),
            recruitmentRoute = "UPSC NDA Written Exam + 5-Day SSB Interview + Medical",
            entrySalaryLpa = 10.5,
            midSalaryLpa = 17.0,
            seniorSalaryLpa = 28.0,
            salaryRangeLabel = "Entry ₹9.5–12L • Mid ₹15–20L • Senior ₹24–32L/yr + allowances",
            locationType = "Khadakwasla (Training) & Pan-India Postings",
            growthPath = "Lieutenant → Captain → Major → Lt. Colonel → Colonel+",
            topSkillIds = listOf("skill_communication", "skill_aptitude"),
            requiredExamIds = listOf("nda"),
            roadmapTimeline = listOf(
                TimelineStep("11th–12th", "PUC / Class 12", "Maintain fitness + Maths & GAT speed"),
                TimelineStep("Exam", "UPSC NDA (Apr/Sep)", "Clear Maths + GAT written cutoff"),
                TimelineStep("3+1 Yrs", "NDA + IMA/INA/AFA", "Free degree + officer commission")
            ),
            demandScore = 82,
            growthScore = 92,
            officialUrl = "https://upsc.gov.in/",
            source = "UPSC NDA & 7th CPC Defence Pay Matrix",
            lastUpdated = "2026-02"
        ),
        CareerJobProfile(
            id = "kpsc_kas_fda",
            role = "Karnataka Govt Officer (KPSC KAS / FDA / SDA)",
            sector = JobSector.GOVERNMENT,
            field = "Karnataka State Administration",
            requiredQualification = "2nd PUC (SDA) or Any Bachelor's Degree (FDA / KAS)",
            courseTags = listOf("PUC Arts", "PUC Commerce", "PUC Science", "Degree", "Arts", "Commerce"),
            goalTags = listOf("GOVERNMENT_JOB"),
            interestTags = listOf("teaching", "finance", "others", "business"),
            recruitmentRoute = "KPSC Written Exam (Prelims + Mains + Personality Test for KAS)",
            entrySalaryLpa = 5.0,
            midSalaryLpa = 9.0,
            seniorSalaryLpa = 16.0,
            salaryRangeLabel = "Entry ₹4.2–7.2L • Mid ₹8–12L • Senior ₹14–19L/yr",
            locationType = "Karnataka State Secretariats & Taluk/District Offices",
            growthPath = "FDA / Tehsildar / AC → Deputy Commissioner / Joint Secretary",
            topSkillIds = listOf("skill_communication", "skill_aptitude"),
            requiredExamIds = listOf("kpsc_exam", "cuet_ug"),
            roadmapTimeline = listOf(
                TimelineStep("PUC / Degree", "Arts / Commerce / Science", "Build strong NCERT History, Polity, Economy & Kannada"),
                TimelineStep("Prep", "Karnataka GK + Essay", "Practice KPSC previous papers & current affairs"),
                TimelineStep("Service", "State Civil Service", "Direct district & state governance roles")
            ),
            demandScore = 91,
            growthScore = 85,
            officialUrl = "https://kpsc.kar.nic.in/",
            source = "KPSC Karnataka & State Pay Commission",
            lastUpdated = "2026-02"
        ),
        CareerJobProfile(
            id = "upsc_cse",
            role = "UPSC Civil Services (IAS / IPS / IFS)",
            sector = JobSector.GOVERNMENT,
            field = "All-India Civil Services",
            requiredQualification = "Any Bachelor's Degree from a recognized University",
            courseTags = listOf("PUC Arts", "PUC Science", "PUC Commerce", "Degree"),
            goalTags = listOf("GOVERNMENT_JOB", "HIGHER_STUDIES"),
            interestTags = listOf("others", "teaching", "defence"),
            recruitmentRoute = "UPSC Prelims + Mains (9 Papers) + Interview",
            entrySalaryLpa = 10.0,
            midSalaryLpa = 18.0,
            seniorSalaryLpa = 28.0,
            salaryRangeLabel = "Entry ₹9–11L • Mid ₹16–22L • Senior ₹25–32L/yr + govt residence",
            locationType = "Districts, State Capitals & Central Ministries",
            growthPath = "SDM / ASP → District Collector / SP → Joint Secretary → Cabinet Secretary",
            topSkillIds = listOf("skill_communication", "skill_aptitude"),
            requiredExamIds = listOf("upsc_cse_exam", "cuet_ug"),
            roadmapTimeline = listOf(
                TimelineStep("PUC + Degree", "Strong Reading Habit", "Choose Humanities/Commerce/Tech degree + NCERT foundation"),
                TimelineStep("1–2 Yrs", "Mains Answer Writing", "Optional subject + Ethics + GS Papers I–IV"),
                TimelineStep("Selection", "LBSNAA Mussoorie", "All-India service allocation")
            ),
            demandScore = 89,
            growthScore = 95,
            officialUrl = "https://upsc.gov.in/",
            source = "UPSC Official Civil Services Portal",
            lastUpdated = "2026-02"
        ),
        CareerJobProfile(
            id = "ibps_sbi_po",
            role = "Public Sector Bank Officer (IBPS / SBI PO)",
            sector = JobSector.GOVERNMENT,
            field = "Public Sector Banking",
            requiredQualification = "Any Bachelor's Degree (Commerce / Finance preferred edge)",
            courseTags = listOf("PUC Commerce", "BCom", "BBA", "Degree", "Commerce"),
            goalTags = listOf("GOVERNMENT_JOB", "EARLY_JOB"),
            interestTags = listOf("finance", "business"),
            recruitmentRoute = "IBPS PO / SBI PO Prelims + Mains + Interview",
            entrySalaryLpa = 8.0,
            midSalaryLpa = 13.0,
            seniorSalaryLpa = 22.0,
            salaryRangeLabel = "Entry ₹7–9.5L • Mid ₹12–15L • Senior ₹19–26L/yr",
            locationType = "Metro & District Bank Branches Across India",
            growthPath = "Probationary Officer → Branch Manager → Regional Manager → AGM/GM",
            topSkillIds = listOf("skill_aptitude", "skill_excel_finance", "skill_communication"),
            requiredExamIds = listOf("ibps_po_exam", "cuet_ug"),
            roadmapTimeline = listOf(
                TimelineStep("Degree", "B.Com / BBA / B.Sc", "Build fast mental math, Data Interpretation & English"),
                TimelineStep("6 Mos", "Mock Test Speed", "Daily Prelims + Mains DI, Reasoning & Banking Awareness"),
                TimelineStep("Career", "PO -> Scale IV/V", "Leased accommodation, medical & fast internal promotions")
            ),
            demandScore = 93,
            growthScore = 86,
            officialUrl = "https://www.ibps.in/",
            source = "IBPS & SBI Recruitment Portals",
            lastUpdated = "2026-02"
        ),
        CareerJobProfile(
            id = "ssc_cgl",
            role = "SSC CGL Central Govt Inspector (Income Tax / GST / CAG)",
            sector = JobSector.GOVERNMENT,
            field = "Central Revenue & Ministries",
            requiredQualification = "Any Bachelor's Degree",
            courseTags = listOf("PUC Commerce", "PUC Arts", "PUC Science", "Degree", "Commerce"),
            goalTags = listOf("GOVERNMENT_JOB"),
            interestTags = listOf("finance", "others"),
            recruitmentRoute = "SSC CGL Tier-1 + Tier-2 CBT",
            entrySalaryLpa = 6.5,
            midSalaryLpa = 10.5,
            seniorSalaryLpa = 16.5,
            salaryRangeLabel = "Entry ₹6–8.2L • Mid ₹9.5–12L • Senior ₹15–19L/yr",
            locationType = "Major Cities & State HQs",
            growthPath = "Inspector / ASO → Income Tax Officer / Section Officer → Assistant Commissioner",
            topSkillIds = listOf("skill_aptitude", "skill_excel_finance", "skill_communication"),
            requiredExamIds = listOf("ssc_cgl_je"),
            roadmapTimeline = listOf(
                TimelineStep("Degree", "Any Stream", "Focus on Quantitative Maths, English Grammar & Reasoning"),
                TimelineStep("Tier 1 & 2", "Accuracy + Typing", "Clear Tier-2 + Computer Proficiency Test"),
                TimelineStep("Posting", "CBIC / CBDT / MEA", "Central Group-B posts")
            ),
            demandScore = 94,
            growthScore = 84,
            officialUrl = "https://ssc.gov.in/",
            source = "SSC CGL Examination Notices",
            lastUpdated = "2026-02"
        ),
        CareerJobProfile(
            id = "govt_teacher_tet",
            role = "Government School Teacher (KTET / CTET / GPSTR)",
            sector = JobSector.GOVERNMENT,
            field = "Public Education",
            requiredQualification = "2nd PUC + D.El.Ed (Primary) or Degree + B.Ed (High School)",
            courseTags = listOf("PUC Arts", "PUC Science", "PUC Commerce", "Arts", "Degree"),
            goalTags = listOf("GOVERNMENT_JOB"),
            interestTags = listOf("teaching", "others"),
            recruitmentRoute = "KTET / CTET Qualification + State GPSTR / HSTR Merit Exam",
            entrySalaryLpa = 4.5,
            midSalaryLpa = 7.5,
            seniorSalaryLpa = 12.0,
            salaryRangeLabel = "Entry ₹4.0–5.2L • Mid ₹7–8.5L • Senior ₹10–14L/yr",
            locationType = "Karnataka Govt & Aided Schools",
            growthPath = "Primary / High School Teacher → Headmaster → Block Education Officer (BEO)",
            topSkillIds = listOf("skill_communication", "skill_clinical_research"),
            requiredExamIds = listOf("tet_exam", "cuet_ug"),
            roadmapTimeline = listOf(
                TimelineStep("2nd PUC / Degree", "D.El.Ed or B.Ed", "Subject mastery + child pedagogy"),
                TimelineStep("Exam", "KTET / CTET + GPSTR", "Qualify TET then score high in state recruitment"),
                TimelineStep("Impact", "Govt Educator", "Stable pay scale, vacations & social impact")
            ),
            demandScore = 88,
            growthScore = 79,
            officialUrl = "https://schooleducation.karnataka.gov.in/",
            source = "Dept. of School Education, Govt. of Karnataka",
            lastUpdated = "2026-02"
        ),

        // === PRIVATE JOBS ===
        CareerJobProfile(
            id = "sde_product",
            role = "Software & AI Product Engineer",
            sector = JobSector.PRIVATE,
            field = "Product Tech & AI",
            requiredQualification = "B.E./B.Tech CSE/ISE, BCA+MCA, or Diploma CSE + Strong Portfolio",
            courseTags = listOf("PCMC", "Diploma CSE", "BE CSE", "CSE", "Tech"),
            goalTags = listOf("PRIVATE_JOB", "HIGHER_STUDIES", "BUSINESS"),
            interestTags = listOf("tech", "design"),
            recruitmentRoute = "Online Coding Assessment + DSA + System Design + Interviews",
            entrySalaryLpa = 9.0,
            midSalaryLpa = 20.0,
            seniorSalaryLpa = 42.0,
            salaryRangeLabel = "Entry ₹7–15L • Mid ₹18–28L • Senior ₹35–60L+/yr",
            locationType = "Bengaluru, Hyderabad, Pune & Remote",
            growthPath = "SDE-1 → SDE-2 → Senior SDE → Staff Engineer / AI Architect",
            topSkillIds = listOf("skill_dsa", "skill_fullstack_web", "skill_data_ai", "skill_cloud_devops"),
            requiredExamIds = listOf("kcet", "jee_main", "dcet", "pgcet"),
            roadmapTimeline = listOf(
                TimelineStep("10th–12th/Dip", "PCMC or Diploma CSE", "Learn Python/Java/Web early & build GitHub repos"),
                TimelineStep("Degree", "B.E. / BCA / DCET", "Solve DSA + build 3 real deployed apps + internships"),
                TimelineStep("Placement", "Tech Interviews", "Crack coding + system design rounds"),
                TimelineStep("Growth", "SDE-1 -> Staff / AI Lead", "Fastest compounding salary curve in private tech")
            ),
            demandScore = 97,
            growthScore = 98,
            officialUrl = "https://nptel.ac.in/",
            source = "Public Tech Compensation Surveys & NASSCOM Trends",
            lastUpdated = "2026-02"
        ),
        CareerJobProfile(
            id = "it_services_dev",
            role = "IT Services & Cloud Developer (TCS / Infosys / Wipro)",
            sector = JobSector.PRIVATE,
            field = "Enterprise IT Services",
            requiredQualification = "Diploma CSE/ECE, BCA, B.Sc CS, or B.E./B.Tech (Any Branch)",
            courseTags = listOf("PCMC", "PCME", "Diploma CSE", "Diploma ECE", "BE", "CSE"),
            goalTags = listOf("PRIVATE_JOB", "EARLY_JOB"),
            interestTags = listOf("tech"),
            recruitmentRoute = "Campus Drive / NQT Aptitude + Coding + Technical/HR Interview",
            entrySalaryLpa = 4.2,
            midSalaryLpa = 9.5,
            seniorSalaryLpa = 19.0,
            salaryRangeLabel = "Entry ₹3.6–5.5L • Mid ₹8–12L • Senior ₹16–24L/yr",
            locationType = "Bengaluru, Mysuru, Mangaluru, Hubballi & Hybrid",
            growthPath = "System Engineer → Senior Analyst → Tech Lead → Solution Architect",
            topSkillIds = listOf("skill_aptitude", "skill_fullstack_web", "skill_cloud_devops", "skill_interview_prep"),
            requiredExamIds = listOf("kcet", "dcet", "pgcet"),
            roadmapTimeline = listOf(
                TimelineStep("Diploma / Degree", "Any STEM Branch", "Maintain 60%+ marks with zero active backlogs"),
                TimelineStep("Prep", "Aptitude + 1 Language", "SQL + Java/Python + 1 full-stack project"),
                TimelineStep("Switch/Grow", "Cloud / Data Upskilling", "Specialize in Cloud or AI to jump to 10–20 LPA")
            ),
            demandScore = 94,
            growthScore = 85,
            officialUrl = "https://www.nasscom.in/",
            source = "NASSCOM & Public Campus Placement Disclosures",
            lastUpdated = "2026-02"
        ),
        CareerJobProfile(
            id = "ev_battery_eng",
            role = "EV Powertrain & Battery Systems Engineer",
            sector = JobSector.PRIVATE,
            field = "Electric Vehicles & Clean Tech",
            requiredQualification = "Diploma / B.E. in EEE, ECE, Mechanical, or Automobile",
            courseTags = listOf("Diploma EEE", "Diploma Automobile", "Diploma ECE", "BE EEE", "PCME", "EEE"),
            goalTags = listOf("PRIVATE_JOB", "EARLY_JOB", "BUSINESS"),
            interestTags = listOf("electrical", "mechanical", "tech"),
            recruitmentRoute = "Technical Portfolio + Hardware/Firmware Assessment + Interview",
            entrySalaryLpa = 5.5,
            midSalaryLpa = 11.5,
            seniorSalaryLpa = 24.0,
            salaryRangeLabel = "Entry ₹4.5–7.5L • Mid ₹10–15L • Senior ₹20–30L/yr",
            locationType = "Bengaluru, Hosur, Tumakuru, Pune, Chennai",
            growthPath = "EV Testing / BMS Engineer → Powertrain Lead → Vehicle Systems Architect",
            topSkillIds = listOf("skill_ev_battery", "skill_embedded_c", "skill_matlab", "skill_power_electronics"),
            requiredExamIds = listOf("dcet", "kcet", "gate"),
            roadmapTimeline = listOf(
                TimelineStep("Diploma / BE", "EEE / Mech / Auto", "Pick EV hardware/battery mini-projects"),
                TimelineStep("Skills", "BMS + Embedded C + MATLAB", "Complete ASDC / NPTEL EV certifications"),
                TimelineStep("Industry", "EV OEMs & Startups", "Join Ather, Ola Electric, Bosch, TVS, or Tier-1s")
            ),
            demandScore = 93,
            growthScore = 96,
            officialUrl = "https://www.asdc.org.in/",
            source = "ASDC & Karnataka EV Mobility Cluster Reports",
            lastUpdated = "2026-02"
        ),
        CareerJobProfile(
            id = "plc_automation_eng",
            role = "PLC, SCADA & Robotics Automation Engineer",
            sector = JobSector.PRIVATE,
            field = "Industrial Automation",
            requiredQualification = "ITI (Electrician/Electronics) + Exp, Diploma EEE/ECE, or B.E.",
            courseTags = listOf("Diploma EEE", "Diploma ECE", "ITI Electrician", "ITI Electronics", "EEE"),
            goalTags = listOf("PRIVATE_JOB", "EARLY_JOB"),
            interestTags = listOf("electrical", "mechanical"),
            recruitmentRoute = "Hands-on PLC/Panel Test + Site Engineering Interview",
            entrySalaryLpa = 4.2,
            midSalaryLpa = 9.0,
            seniorSalaryLpa = 18.0,
            salaryRangeLabel = "Entry ₹3.5–5.5L • Mid ₹8–12L • Senior ₹15–22L/yr",
            locationType = "Industrial Corridors (Bengaluru, Peenya, Pune, Gulf Overseas)",
            growthPath = "Commissioning Engineer → Lead Automation Engineer → Plant Automation Head",
            topSkillIds = listOf("skill_plc_scada", "skill_autocad_electrical", "skill_hv_safety", "skill_embedded_c"),
            requiredExamIds = listOf("dcet"),
            roadmapTimeline = listOf(
                TimelineStep("ITI / Diploma", "Electrical / Electronics", "Master relays, contactors, VFDs & sensors"),
                TimelineStep("Hands-on", "PLC Ladder + SCADA", "Build 2 panel + HMI automation projects"),
                TimelineStep("Career", "OEMs & Global Plants", "High overseas & EPC demand after 3 yrs")
            ),
            demandScore = 91,
            growthScore = 88,
            officialUrl = "https://www.skillindiadigital.gov.in/",
            source = "Skill India Digital & Industrial Automation Surveys",
            lastUpdated = "2026-02"
        ),
        CareerJobProfile(
            id = "core_cad_design",
            role = "Core Mechanical CAD & Manufacturing Engineer",
            sector = JobSector.PRIVATE,
            field = "Automotive & Aerospace Manufacturing",
            requiredQualification = "Diploma / B.E. Mechanical or Automobile (ITI CNC for Shopfloor)",
            courseTags = listOf("Diploma Mechanical", "Diploma Automobile", "ITI Fitter", "BE Mechanical"),
            goalTags = listOf("PRIVATE_JOB", "EARLY_JOB"),
            interestTags = listOf("mechanical", "design"),
            recruitmentRoute = "CAD Modelling Test + Core Interview (Bosch, Tata, TVS, L&T)",
            entrySalaryLpa = 4.5,
            midSalaryLpa = 9.5,
            seniorSalaryLpa = 18.5,
            salaryRangeLabel = "Entry ₹3.8–6.0L • Mid ₹8–12L • Senior ₹15–24L/yr",
            locationType = "Bengaluru, Belagavi, Mysuru, Pune, Chennai",
            growthPath = "GET / Design Engineer → Senior R&D Engineer → Engineering Manager",
            topSkillIds = listOf("skill_cad_solidworks", "skill_cnc_automation", "skill_matlab", "skill_communication"),
            requiredExamIds = listOf("dcet", "kcet", "gate"),
            roadmapTimeline = listOf(
                TimelineStep("Diploma / BE", "Mechanical / Auto", "Strong engineering drawing & manufacturing basics"),
                TimelineStep("Portfolio", "SolidWorks + GD&T", "Publish 3 CAD assemblies & FEA stress reports"),
                TimelineStep("Growth", "R&D / Tool Design", "Aerospace & EV supply chains in Karnataka")
            ),
            demandScore = 87,
            growthScore = 83,
            officialUrl = "https://www.gttc.karnataka.gov.in/",
            source = "GTTC Karnataka & Core Engineering Placement Data",
            lastUpdated = "2026-02"
        ),
        CareerJobProfile(
            id = "fintech_analyst",
            role = "Chartered Accountant / FinTech Financial Analyst",
            sector = JobSector.PRIVATE,
            field = "Finance, Audit & FinTech",
            requiredQualification = "CA Qualification, B.Com/BBA + Financial Modelling, or MBA Finance",
            courseTags = listOf("PUC Commerce", "Commerce", "CA", "BBA", "BCom"),
            goalTags = listOf("PRIVATE_JOB", "BUSINESS", "HIGHER_STUDIES"),
            interestTags = listOf("finance", "business"),
            recruitmentRoute = "CA Route (ICAI) or Campus / Case-Study & Excel Assessment",
            entrySalaryLpa = 8.5,
            midSalaryLpa = 16.0,
            seniorSalaryLpa = 35.0,
            salaryRangeLabel = "Entry ₹6–12L (CA) / ₹4–7L (Grad) • Mid ₹14–22L • Senior ₹30–50L+/yr",
            locationType = "Bengaluru, Mumbai, Gurugram & Remote Advisory",
            growthPath = "Articleship / Analyst → Associate / Manager → VP Finance / Partner / CFO",
            topSkillIds = listOf("skill_excel_finance", "skill_tally_gst", "skill_data_ai", "skill_communication"),
            requiredExamIds = listOf("ca_foundation", "cuet_ug", "pgcet"),
            roadmapTimeline = listOf(
                TimelineStep("2nd PUC", "Commerce", "Start CA Foundation or top B.Com/BBA"),
                TimelineStep("Skills", "Excel + GST + SQL", "Master 3-statement valuation & corporate compliance"),
                TimelineStep("Career", "Big-4 / FinTech / Practice", "High-ceiling advisory or independent CA firm")
            ),
            demandScore = 92,
            growthScore = 91,
            officialUrl = "https://www.icai.org/",
            source = "ICAI Placement Reports & FinTech Salary Surveys",
            lastUpdated = "2026-02"
        ),
        CareerJobProfile(
            id = "healthcare_clinical",
            role = "Medical Doctor / Clinical & Pharma Specialist",
            sector = JobSector.PRIVATE,
            field = "Healthcare & Life Sciences",
            requiredQualification = "2nd PUC PCMB → NEET UG → MBBS / B.Pharm / Allied Health",
            courseTags = listOf("PCMB", "PUC Science", "Medical"),
            goalTags = listOf("HIGHER_STUDIES", "PRIVATE_JOB", "GOVERNMENT_JOB"),
            interestTags = listOf("medical"),
            recruitmentRoute = "NEET UG Merit → Medical College + Internship → Residency / Hospital",
            entrySalaryLpa = 8.0,
            midSalaryLpa = 18.0,
            seniorSalaryLpa = 36.0,
            salaryRangeLabel = "Entry ₹6.5–10L • Mid ₹15–24L • Senior ₹30–55L+/yr (MD/MS)",
            locationType = "Teaching Hospitals, Multi-Specialty & Rural Health Centres",
            growthPath = "MBBS Intern → Junior Resident → MD/MS Specialist → Senior Consultant",
            topSkillIds = listOf("skill_clinical_research", "skill_communication"),
            requiredExamIds = listOf("neet_ug", "kcet"),
            roadmapTimeline = listOf(
                TimelineStep("2nd PUC", "PCMB / PCB", "Deep NCERT Biology, Organic Chem & Physics MCQ accuracy"),
                TimelineStep("5.5 Yrs", "MBBS / B.Pharm", "Clinical rotations & research exposure"),
                TimelineStep("PG", "MD/MS Specialization", "High impact & lifelong clinical demand")
            ),
            demandScore = 95,
            growthScore = 93,
            officialUrl = "https://neet.nta.nic.in/",
            source = "NMC / NTA & Public Hospital Pay Surveys",
            lastUpdated = "2026-02"
        ),
        CareerJobProfile(
            id = "startup_product_ux",
            role = "Startup Product Designer & Growth Builder",
            sector = JobSector.PRIVATE,
            field = "Startups & Digital Products",
            requiredQualification = "Any Stream (PUC/Diploma/Degree) + Design/Product Portfolio",
            courseTags = listOf("PUC Arts", "PUC Commerce", "PCMC", "Diploma CSE", "Degree"),
            goalTags = listOf("PRIVATE_JOB", "BUSINESS"),
            interestTags = listOf("design", "business", "tech"),
            recruitmentRoute = "Portfolio Case-Study Review + Design Challenge + Founder Round",
            entrySalaryLpa = 6.5,
            midSalaryLpa = 15.0,
            seniorSalaryLpa = 30.0,
            salaryRangeLabel = "Entry ₹5–9L • Mid ₹12–20L • Senior ₹25–40L/yr",
            locationType = "Bengaluru Startup Hub & Remote",
            growthPath = "Junior Designer / APM → Product Designer / PM → Head of Product",
            topSkillIds = listOf("skill_fullstack_web", "skill_communication", "skill_interview_prep"),
            requiredExamIds = listOf("cuet_ug", "nata"),
            roadmapTimeline = listOf(
                TimelineStep("Any Stream", "Build Curiosity", "Study user problems, Figma wireframes & business metrics"),
                TimelineStep("Portfolio", "3 Real Case Studies", "Redesign local apps or launch a small campus tool"),
                TimelineStep("Career", "Startup Builder", "Strong path to entrepreneurship or PM roles")
            ),
            demandScore = 86,
            growthScore = 92,
            officialUrl = "https://www.startupindia.gov.in/",
            source = "Startup India & Product Community Surveys",
            lastUpdated = "2026-02"
        ),
        CareerJobProfile(
            id = "police_psi_ips",
            role = "Police Officer (KSP PSI / Constable & IPS Officer)",
            sector = JobSector.GOVERNMENT,
            field = "Police & Law Enforcement",
            requiredQualification = "2nd PUC (Constable) or Any Bachelor's Degree (PSI / CAPF / UPSC IPS)",
            courseTags = listOf("PUC Arts", "PUC Commerce", "PUC Science", "Degree", "Arts", "Commerce"),
            goalTags = listOf("GOVERNMENT_JOB"),
            interestTags = listOf("defence", "others"),
            recruitmentRoute = "KSP Physical Endurance + Written Exam (PSI/PC) or UPSC CSE (IPS)",
            entrySalaryLpa = 6.2,
            midSalaryLpa = 12.0,
            seniorSalaryLpa = 24.0,
            salaryRangeLabel = "Entry ₹4.2–9.5L (PC/PSI/IPS) • Mid ₹10–16L • Senior ₹20–30L/yr",
            locationType = "District Police Units, Cyber Crime & State Police HQ",
            growthPath = "Constable / PSI → Police Inspector → DySP → SP → IG / DGP",
            topSkillIds = listOf("skill_law_polity_ethics", "skill_physical_endurance", "skill_aptitude", "skill_communication"),
            requiredExamIds = listOf("ksp_psi_exam", "upsc_cse_exam", "kpsc_exam"),
            roadmapTimeline = listOf(
                TimelineStep("10th–PUC", "Any Stream + NCC/Sports", "Build daily running endurance & general awareness"),
                TimelineStep("Degree", "Any UG (BA / B.Com / B.Sc / B.E.)", "Unlocks PSI, CAPF AC, and UPSC IPS simultaneously"),
                TimelineStep("Selection", "ET/PST + Written Test", "Clear 1600m run, written GK/essay & interview"),
                TimelineStep("Service", "Uniformed Leadership", "Law & order, cybercrime & public safety")
            ),
            demandScore = 94,
            growthScore = 89,
            officialUrl = "https://ksp.karnataka.gov.in/",
            source = "Karnataka State Police & UPSC IPS Pay Matrix",
            lastUpdated = "2026-02"
        ),
        CareerJobProfile(
            id = "forest_officer_ifs",
            role = "Forest Officer (UPSC IFoS & KPSC ACF / RFO)",
            sector = JobSector.GOVERNMENT,
            field = "Forestry, Wildlife & Environment",
            requiredQualification = "Bachelor's in Science, Forestry, Agriculture, Veterinary, or Engineering",
            courseTags = listOf("PUC Science", "PCMB", "PCMC", "Science", "BE"),
            goalTags = listOf("GOVERNMENT_JOB", "HIGHER_STUDIES"),
            interestTags = listOf("medical", "others", "defence"),
            recruitmentRoute = "KPSC RFO/ACF Written + 25km Walk Test, or UPSC IFoS (Prelims + Mains)",
            entrySalaryLpa = 8.0,
            midSalaryLpa = 14.5,
            seniorSalaryLpa = 26.0,
            salaryRangeLabel = "Entry ₹5.5–10L (RFO/ACF/IFS) • Mid ₹12–18L • Senior ₹22–30L/yr",
            locationType = "Western Ghats, National Parks, Tiger Reserves & Forest Circles",
            growthPath = "Range Forest Officer (RFO) → ACF → DFO / DCF → Chief Conservator of Forests",
            topSkillIds = listOf("skill_ecology_forestry", "skill_physical_endurance", "skill_law_polity_ethics"),
            requiredExamIds = listOf("forest_exam", "kpsc_exam", "kcet"),
            roadmapTimeline = listOf(
                TimelineStep("10th–PUC", "PUC Science (PCMB/PCM)", "Science/Maths keeps Forestry, Agri & Engg degrees open"),
                TimelineStep("Degree", "B.Sc Forestry / Agri / Science / B.E.", "Join UAS/GKVK Forestry or core B.Sc/B.E. program"),
                TimelineStep("Exam", "KPSC RFO/ACF or UPSC IFoS", "Clear Science/Forestry papers + 25km endurance walk"),
                TimelineStep("Career", "Forest Conservation Leader", "Protect wildlife, watersheds & eco-tourism")
            ),
            demandScore = 84,
            growthScore = 88,
            officialUrl = "https://aranya.gov.in/",
            source = "Karnataka Forest Dept & UPSC IFoS Portal",
            lastUpdated = "2026-02"
        ),
        CareerJobProfile(
            id = "fashion_designer",
            role = "Fashion Designer, Stylist & Apparel Brand Creator",
            sector = JobSector.PRIVATE,
            field = "Fashion, Textiles & Design",
            requiredQualification = "10th + Diploma ADFT, OR Any 2nd PUC → NIFT/NID B.Des or B.Sc Fashion Design",
            courseTags = listOf("PUC Arts", "PUC Commerce", "PUC Science", "Diploma Fashion", "Design"),
            goalTags = listOf("PRIVATE_JOB", "BUSINESS", "HIGHER_STUDIES"),
            interestTags = listOf("design", "business"),
            recruitmentRoute = "Design Portfolio + NIFT/NID Entrance + Studio Internship / Own Brand",
            entrySalaryLpa = 4.8,
            midSalaryLpa = 11.5,
            seniorSalaryLpa = 26.0,
            salaryRangeLabel = "Entry ₹3.8–7L • Mid ₹10–16L • Senior ₹20–40L+/yr (or Brand Profits)",
            locationType = "Bengaluru, Mumbai, Delhi NCR, Tiruppur & Boutique Studios",
            growthPath = "Assistant Designer → Senior Designer / Merchandiser → Creative Director / Label Owner",
            topSkillIds = listOf("skill_fashion_sketching", "skill_fashion_cad_textiles", "skill_business_economics", "skill_communication"),
            requiredExamIds = listOf("nift_nid_uceed", "cuet_ug"),
            roadmapTimeline = listOf(
                TimelineStep("After 10th", "Any PUC OR Diploma ADFT", "Sketch daily, explore local textiles & build a lookbook"),
                TimelineStep("3–4 Yrs", "NIFT / NID / B.Des Fashion", "Master draping, pattern CAD & apparel merchandising"),
                TimelineStep("Launch", "Studio / Export / D2C Label", "Intern at fashion houses or launch a boutique/online label"),
                TimelineStep("Growth", "Creative Director / Founder", "Scale sustainable & heritage fashion collections")
            ),
            demandScore = 83,
            growthScore = 89,
            officialUrl = "https://www.nift.ac.in/",
            source = "NIFT Placement Reports & Apparel Export Council",
            lastUpdated = "2026-02"
        ),
        CareerJobProfile(
            id = "businessman_founder",
            role = "Businessman / MSME & Startup Entrepreneur",
            sector = JobSector.PRIVATE,
            field = "Business, Trade & Startups",
            requiredQualification = "Any Stream (Commerce / Tech / ITI / Diploma) + Practical Finance & Sales Skills",
            courseTags = listOf("PUC Commerce", "Diploma", "ITI", "PCMC", "BBA", "BCom", "Commerce"),
            goalTags = listOf("BUSINESS", "EARLY_JOB"),
            interestTags = listOf("business", "finance", "tech", "design"),
            recruitmentRoute = "Self-Started Venture, Family Business Modernization, or Incubator (Startup Karnataka / Mudra)",
            entrySalaryLpa = 5.0,
            midSalaryLpa = 18.0,
            seniorSalaryLpa = 45.0,
            salaryRangeLabel = "Varies widely: Year 1 ₹2–8L profit • Year 5 ₹12–50L+ (depends on execution)",
            locationType = "Local District Markets, Manufacturing Hubs, or Online Pan-India",
            growthPath = "Micro-Business / Side Hustle → Registered MSME / D2C Brand → Multi-City Enterprise",
            topSkillIds = listOf("skill_business_economics", "skill_msme_operations", "skill_tally_gst", "skill_excel_finance"),
            requiredExamIds = listOf("cuet_ug", "ca_foundation", "pgcet"),
            roadmapTimeline = listOf(
                TimelineStep("Foundation", "Learn A Craft or Trade", "Combine Commerce/Tech/ITI skill with basic accounting"),
                TimelineStep("Validate", "First 10 Paying Customers", "Test demand small without heavy debt; learn unit margins"),
                TimelineStep("Register", "Udyam + GST + Govt Grants", "Use Startup Karnataka Elevate, PMEGP, or Mudra schemes"),
                TimelineStep("Scale", "Team & Distribution", "Systematize operations, quality & digital marketing")
            ),
            demandScore = 90,
            growthScore = 96,
            officialUrl = "https://www.startup.karnataka.gov.in/",
            source = "Startup Karnataka & Ministry of MSME Schemes",
            lastUpdated = "2026-02"
        ),
        CareerJobProfile(
            id = "college_professor",
            role = "College Professor & Academic Researcher (UGC-NET / Ph.D.)",
            sector = JobSector.GOVERNMENT,
            field = "Higher Education & Research",
            requiredQualification = "UG + Master's Degree (55%+) + UGC-NET / CSIR-NET / KSET + Ph.D.",
            courseTags = listOf("PUC Science", "PUC Arts", "PUC Commerce", "Degree", "Arts", "Science", "Commerce"),
            goalTags = listOf("HIGHER_STUDIES", "GOVERNMENT_JOB"),
            interestTags = listOf("teaching", "others"),
            recruitmentRoute = "UGC-NET / CSIR-NET / KSET + University Selection & Ph.D.",
            entrySalaryLpa = 8.5,
            midSalaryLpa = 15.0,
            seniorSalaryLpa = 26.0,
            salaryRangeLabel = "Entry ₹7–10L (7th CPC Asst Prof) • Mid ₹13–18L • Senior ₹22–30L/yr",
            locationType = "Universities, Degree Colleges, IITs/NITs & Research Institutes",
            growthPath = "JRF / Ph.D. Scholar → Assistant Professor → Associate Professor → Professor / Dean",
            topSkillIds = listOf("skill_pedagogy_research", "skill_communication", "skill_data_ai"),
            requiredExamIds = listOf("ugc_net_exam", "cuet_ug", "gate"),
            roadmapTimeline = listOf(
                TimelineStep("UG 3–4 Yrs", "Honours Degree", "Pick your favorite passion subject (Science/Arts/Commerce/Engg)"),
                TimelineStep("PG 2 Yrs", "Master's + UGC-NET/GATE", "Clear NET/JRF during Master's for ₹37,000+/mo fellowship"),
                TimelineStep("Ph.D. / Lect", "Research & Assistant Prof", "Join Govt/Private university faculty or research lab")
            ),
            demandScore = 84,
            growthScore = 86,
            officialUrl = "https://ugcnet.nta.ac.in/",
            source = "UGC 7th Pay Commission Academic Matrix",
            lastUpdated = "2026-02"
        ),
        CareerJobProfile(
            id = "advocate_judge",
            role = "Advocate, Corporate Counsel & Judicial Officer",
            sector = JobSector.PRIVATE,
            field = "Law & Judiciary",
            requiredQualification = "Any 2nd PUC → 5-Yr Integrated LL.B (CLAT) or Any Degree → 3-Yr LL.B",
            courseTags = listOf("PUC Arts", "PUC Commerce", "PUC Science", "Degree", "Arts", "Commerce"),
            goalTags = listOf("HIGHER_STUDIES", "GOVERNMENT_JOB", "PRIVATE_JOB"),
            interestTags = listOf("others", "defence", "finance"),
            recruitmentRoute = "CLAT / KSLU Admission → Bar Council Exam (AIBE) → Practice / Law Firm / Civil Judge Exam",
            entrySalaryLpa = 6.0,
            midSalaryLpa = 14.0,
            seniorSalaryLpa = 35.0,
            salaryRangeLabel = "Entry ₹4.5–12L (Corp/Judge) • Mid ₹12–22L • Senior ₹28–60L+/yr",
            locationType = "High Courts, District Courts, Law Firms & Corporate Legal Teams",
            growthPath = "Junior Advocate / Legal Associate → Partner / Senior Counsel / Civil & District Judge",
            topSkillIds = listOf("skill_law_polity_ethics", "skill_communication", "skill_interview_prep"),
            requiredExamIds = listOf("clat", "cuet_ug"),
            roadmapTimeline = listOf(
                TimelineStep("10th–PUC", "Arts / Commerce / Any", "Build reading speed, logic & legal awareness"),
                TimelineStep("5 Yrs / 3 Yrs", "BA/BBA LL.B (CLAT/KSLU)", "Moot courts, legal drafting & court internships"),
                TimelineStep("Career", "Bar / Law Firm / Judiciary", "Clear AIBE or Karnataka Civil Judge exam")
            ),
            demandScore = 87,
            growthScore = 90,
            officialUrl = "https://consortiumofnlus.ac.in/",
            source = "Bar Council & NLU Placement Disclosures",
            lastUpdated = "2026-02"
        )
    ) + MoreJobsData.jobs

    val passions: List<PassionBlueprint> = listOf(
        PassionBlueprint(
            id = "police_ips",
            title = "Police Officer / IPS / PSI",
            subtitle = "Serve law & order from Constable / SI up to IPS",
            streamGuidance = "Any stream works after 10th (PUC Arts/Commerce/Science). Degree opens PSI, CAPF & IPS.",
            educationPath = "10th → 2nd PUC (any stream) + NCC/Fitness → Any Bachelor's Degree → KSP PSI / CAPF / UPSC IPS",
            skillsNeeded = listOf("skill_law_polity_ethics", "skill_physical_endurance", "skill_aptitude", "skill_communication"),
            examIds = listOf("ksp_psi_exam", "upsc_cse_exam", "kpsc_exam"),
            jobIds = listOf("police_psi_ips", "upsc_cse"),
            interestTag = "defence",
            timeline = listOf(
                TimelineStep("10th–PUC", "Any Stream + Fitness", "Join NCC/sports; build daily 1.6 km running stamina"),
                TimelineStep("Degree", "Any UG + GK/Law Prep", "Degree unlocks KSP PSI, CAPF AC & UPSC CSE (IPS)"),
                TimelineStep("Exam & PET", "Physical + Written", "Clear running/medical + GK, Essay & Aptitude"),
                TimelineStep("Service", "PSI / DySP / IPS", "Police Academy training → District leadership")
            )
        ),
        PassionBlueprint(
            id = "ias_admin",
            title = "IAS / KAS Civil Officer",
            subtitle = "District administration, public policy & governance",
            streamGuidance = "Any stream after 10th. PUC Arts (HEPS) gives a strong early base, or pair any degree with NCERT GS.",
            educationPath = "10th → 2nd PUC (Arts / Science / Commerce) → Any Bachelor's Degree → KPSC KAS / UPSC CSE",
            skillsNeeded = listOf("skill_law_polity_ethics", "skill_communication", "skill_aptitude"),
            examIds = listOf("upsc_cse_exam", "kpsc_exam", "cuet_ug"),
            jobIds = listOf("upsc_cse", "kpsc_kas_fda"),
            interestTag = "others",
            timeline = listOf(
                TimelineStep("10th–PUC", "NCERT Foundation", "Master History, Geography, Polity & Economy NCERTs"),
                TimelineStep("Degree", "BA / B.Com / B.Sc / B.E.", "Pick an optional subject you genuinely enjoy"),
                TimelineStep("Mains Prep", "Answer Writing + Ethics", "Practice structured GS answers & Karnataka GK"),
                TimelineStep("Service", "KAS / IAS Leadership", "LBSNAA / ATI training → SDM / DC postings")
            )
        ),
        PassionBlueprint(
            id = "forest_ifs",
            title = "Forest Officer (IFS / RFO)",
            subtitle = "Protect forests, wildlife sanctuaries & Western Ghats",
            streamGuidance = "Science after 10th is essential: PUC Science (PCMB/PCMC) opens Forestry, Agriculture, Science & Engineering.",
            educationPath = "10th → 2nd PUC Science → B.Sc Forestry / Agriculture / Science / B.E. → KPSC RFO/ACF / UPSC IFoS",
            skillsNeeded = listOf("skill_ecology_forestry", "skill_physical_endurance", "skill_law_polity_ethics"),
            examIds = listOf("forest_exam", "kpsc_exam", "kcet"),
            jobIds = listOf("forest_officer_ifs"),
            interestTag = "medical",
            timeline = listOf(
                TimelineStep("10th–PUC", "PUC Science", "Keep Biology/Maths strong for Forestry & Science seats"),
                TimelineStep("Degree", "B.Sc Forestry / Sci / B.E.", "Apply via KCET Agri/Forestry quota or B.Sc/B.Tech"),
                TimelineStep("Exam & Walk", "IFoS / KPSC RFO + 25km", "Clear GS + Forestry/Science papers + walking test"),
                TimelineStep("Service", "RFO → ACF → IFS", "Manage tiger reserves, eco-conservation & forestry")
            )
        ),
        PassionBlueprint(
            id = "engineer",
            title = "Engineer (Software, EV, Core & Space)",
            subtitle = "Build software, EVs, grids, machines & satellites",
            streamGuidance = "Choose PUC PCMC/PCME (for 4-yr B.E. via KCET/JEE) OR 3-yr Polytechnic Diploma (job + DCET 2nd-yr B.E.).",
            educationPath = "10th → PUC Science OR 3-Yr Diploma → B.E./B.Tech (KCET / JEE / DCET) → Core / Tech / PSU",
            skillsNeeded = listOf("skill_dsa", "skill_ev_battery", "skill_plc_scada", "skill_cad_solidworks"),
            examIds = listOf("kcet", "jee_main", "dcet", "gate"),
            jobIds = listOf("sde_product", "ev_battery_eng", "kptcl_ae_je", "isro_drdo_tech", "psu_gate"),
            interestTag = "tech",
            timeline = listOf(
                TimelineStep("10th Pass", "PUC PCM OR Diploma", "Theory + JEE/KCET track OR hands-on 3-yr Diploma"),
                TimelineStep("3–4 Yrs", "B.E. / B.Tech", "Join via KCET/JEE or direct 2nd-yr DCET lateral entry"),
                TimelineStep("Portfolio", "Skills + Projects", "Build real apps, EV packs, CAD models or PLC rigs"),
                TimelineStep("Career", "MNC / Startup / ISRO / PSU", "High-paying product engineering or GATE PSU officer")
            )
        ),
        PassionBlueprint(
            id = "doctor",
            title = "Doctor & Medical Specialist",
            subtitle = "Clinical care, surgery, research & community health",
            streamGuidance = "PUC Science with Biology (PCMB or PCB) is mandatory after 10th for MBBS, BDS, AYUSH & Allied Health.",
            educationPath = "10th → 2nd PUC PCMB → NEET UG → MBBS (5.5 yrs) / BDS / BAMS / B.Sc Nursing → MD/MS",
            skillsNeeded = listOf("skill_clinical_research", "skill_communication"),
            examIds = listOf("neet_ug", "kcet"),
            jobIds = listOf("healthcare_clinical"),
            interestTag = "medical",
            timeline = listOf(
                TimelineStep("10th–PUC", "PUC PCMB / PCB", "Deep NCERT Biology, Organic Chem & Physics MCQs"),
                TimelineStep("Exam", "NEET UG", "Target govt medical quota seats via MCC / KEA"),
                TimelineStep("5.5 Yrs", "MBBS + Internship", "Hospital rotations, patient diagnosis & ethics"),
                TimelineStep("PG", "MD / MS Specialist", "Consultant, surgeon, or public health director")
            )
        ),
        PassionBlueprint(
            id = "fashion_designer",
            title = "Fashion Designer",
            subtitle = "Apparel design, textiles, styling & your own fashion label",
            streamGuidance = "Any PUC stream (Arts/Commerce/Science) OR direct 10th → 3-Yr Diploma in Apparel Design (ADFT).",
            educationPath = "10th → Any PUC or Diploma ADFT → NIFT / NID B.Des or B.Sc Fashion Design → Studio / Own Label",
            skillsNeeded = listOf("skill_fashion_sketching", "skill_fashion_cad_textiles", "skill_business_economics"),
            examIds = listOf("nift_nid_uceed", "cuet_ug"),
            jobIds = listOf("fashion_designer", "startup_product_ux"),
            interestTag = "design",
            timeline = listOf(
                TimelineStep("After 10th", "Any PUC / Diploma ADFT", "Start a daily sketchbook & explore Karnataka handlooms"),
                TimelineStep("Entrance", "NIFT / NID / UCEED", "Practice creative sketching (CAT) & studio craft"),
                TimelineStep("Degree", "B.Des / B.FTech (4 Yrs)", "Master draping, garment construction & apparel CAD"),
                TimelineStep("Launch", "Brand / Export / Label", "Design for leading brands or start your own boutique")
            )
        ),
        PassionBlueprint(
            id = "businessman",
            title = "Businessman / Entrepreneur",
            subtitle = "Startups, MSME manufacturing, retail & family business growth",
            streamGuidance = "PUC Commerce (CEBA/MSBA) is great for finance & GST; Diploma/ITI or PCMC are great for tech/manufacturing startups.",
            educationPath = "10th → PUC Commerce / Tech / Vocational → BBA / B.Com / B.E. + Real Micro-Venture → Scale MSME/Startup",
            skillsNeeded = listOf("skill_business_economics", "skill_msme_operations", "skill_tally_gst", "skill_excel_finance"),
            examIds = listOf("cuet_ug", "ca_foundation", "pgcet"),
            jobIds = listOf("businessman_founder", "fintech_analyst", "startup_product_ux"),
            interestTag = "business",
            timeline = listOf(
                TimelineStep("10th–PUC", "Finance + Craft", "Learn accounting, margins & digital selling early"),
                TimelineStep("Pilot", "First 10 Customers", "Solve one real local problem with minimal capital"),
                TimelineStep("Formalize", "Udyam + Elevate / Mudra", "Register MSME & tap govt startup/subsidy schemes"),
                TimelineStep("Scale", "D2C / B2B Enterprise", "Build repeatable supply chain, branding & team")
            )
        ),
        PassionBlueprint(
            id = "teacher_professor",
            title = "Teacher / College Professor",
            subtitle = "Inspire classrooms, research & academic leadership",
            streamGuidance = "Pick the PUC & Degree stream of the subject you love teaching (Science, Maths, Commerce, Arts or Tech).",
            educationPath = "School: PUC + D.El.Ed / Degree + B.Ed → KTET/CTET. Professor: UG + Master's → UGC-NET / KSET + Ph.D.",
            skillsNeeded = listOf("skill_pedagogy_research", "skill_communication", "skill_clinical_research"),
            examIds = listOf("tet_exam", "ugc_net_exam", "cuet_ug"),
            jobIds = listOf("govt_teacher_tet", "college_professor"),
            interestTag = "teaching",
            timeline = listOf(
                TimelineStep("10th–UG", "Master Core Subject", "Excel in Science, Humanities, Commerce or Engineering"),
                TimelineStep("Track A", "D.El.Ed / B.Ed + KTET", "Qualify for Govt & Private School Teacher posts"),
                TimelineStep("Track B", "PG + UGC-NET + Ph.D.", "Qualify for College Assistant Professor & JRF"),
                TimelineStep("Impact", "Headmaster / Professor", "Shape generations & lead academic research")
            )
        ),
        PassionBlueprint(
            id = "defence",
            title = "Armed Forces Officer (NDA / CDS)",
            subtitle = "Lead in the Indian Army, Navy or Air Force",
            streamGuidance = "PUC Science (PCM) keeps all 3 wings open (Army, Navy & Air Force). Arts/Commerce is eligible for Army wing.",
            educationPath = "10th → 2nd PUC (PCM for IAF/Navy) → UPSC NDA + SSB Interview (or Degree → CDS)",
            skillsNeeded = listOf("skill_physical_endurance", "skill_communication", "skill_aptitude"),
            examIds = listOf("nda"),
            jobIds = listOf("nda_officer"),
            interestTag = "defence",
            timeline = listOf(
                TimelineStep("10th–12th", "PUC + NCC + Sports", "Stay fit & drill Maths + General Ability speed"),
                TimelineStep("Exam", "UPSC NDA / CDS", "Clear written test & 5-day SSB psychology/group tasks"),
                TimelineStep("Training", "NDA Khadakwasla", "3 yrs Academy + 1 yr IMA/INA/AFA commissioning")
            )
        ),
        PassionBlueprint(
            id = "lawyer",
            title = "Advocate & Judge (Law)",
            subtitle = "Courtroom advocacy, corporate law & judicial service",
            streamGuidance = "Any PUC stream (Arts, Commerce, or Science) is equally eligible for 5-year Integrated BA/BBA LL.B.",
            educationPath = "10th → Any 2nd PUC → CLAT / KSLU 5-Yr LL.B → AIBE → Litigation / Corporate / Judiciary",
            skillsNeeded = listOf("skill_law_polity_ethics", "skill_communication", "skill_interview_prep"),
            examIds = listOf("clat", "cuet_ug"),
            jobIds = listOf("advocate_judge"),
            interestTag = "others",
            timeline = listOf(
                TimelineStep("10th–PUC", "Reading & Logic", "Practice comprehension, current affairs & debate"),
                TimelineStep("Entrance", "CLAT / Law Admission", "Enter NLUs or top Karnataka Law Universities"),
                TimelineStep("Career", "Advocate / Judge", "Clear AIBE Bar exam or State Judicial Services")
            )
        ),
        PassionBlueprint(
            id = "finance_ca",
            title = "CA / Banking & FinTech Officer",
            subtitle = "Chartered Accountancy, public banking & corporate finance",
            streamGuidance = "PUC Commerce (Accountancy, Business, Economics + Stats/CS) gives a huge head start after 10th.",
            educationPath = "10th → PUC Commerce → CA Foundation/Inter/Final OR B.Com/BBA → IBPS PO / FinTech",
            skillsNeeded = listOf("skill_excel_finance", "skill_tally_gst", "skill_aptitude"),
            examIds = listOf("ca_foundation", "ibps_po_exam", "cuet_ug"),
            jobIds = listOf("fintech_analyst", "ibps_sbi_po", "ssc_cgl"),
            interestTag = "finance",
            timeline = listOf(
                TimelineStep("10th–PUC", "PUC Commerce", "Master accounting & register for CA Foundation"),
                TimelineStep("3 Yrs", "B.Com + Articleship / Prep", "Combine Tally/Excel/GST with quantitative speed"),
                TimelineStep("Career", "CA / Bank PO / Analyst", "High-ceiling corporate, banking or own CA practice")
            )
        )
    )

    fun skillById(id: String): CareerSkillDetail? = skills.find { it.id == id }
    fun jobById(id: String): CareerJobProfile? = jobs.find { it.id == id }
    fun passionById(id: String): PassionBlueprint? = passions.find { it.id == id }

    fun matchingNextSteps(state: LocalStudentState): List<NextStepRecommendation> {
        val stage = state.currentStage
        val course = state.courseOrStream.lowercase()
        val chosenPassions = state.passionChoices.mapNotNull { passionById(it) }
        val steps = mutableListOf<NextStepRecommendation>()

        if (chosenPassions.isNotEmpty()) {
            val primaryPassion = chosenPassions.first()
            steps += NextStepRecommendation(
                title = "Passion Path: ${primaryPassion.title}",
                description = primaryPassion.educationPath,
                actionTarget = "CAREERS"
            )
        }

        when {
            stage in listOf("8th", "9th", "10th") -> {
                steps += NextStepRecommendation(
                    title = "Compare PUC vs Diploma vs ITI",
                    description = "Take the 5-question path finder quiz and shortlist your ideal route after 10th.",
                    actionTarget = "EXPLORE"
                )
                steps += NextStepRecommendation(
                    title = "Collect Admission Documents Early",
                    description = "Keep your Karnataka study certificate, RD caste/income certificate & SATS ID ready.",
                    actionTarget = "MORE"
                )
            }
            "diploma" in stage.lowercase() || "diploma" in course -> {
                steps += NextStepRecommendation(
                    title = "Decide: DCET Lateral B.E. vs Core Govt/Private Job",
                    description = "With a Diploma, you can enter 2nd-year B.E. via DCET OR appear directly for RRB JE / SSC JE / KPTCL JE.",
                    actionTarget = "CAREERS"
                )
                steps += NextStepRecommendation(
                    title = "Build 1 High-Paying Industry Skill This Semester",
                    description = "Pick PLC/SCADA, EV Systems, CAD, Apparel CAD, or Full-Stack Web and build a mini-project.",
                    actionTarget = "CAREERS"
                )
            }
            "iti" in stage.lowercase() || "iti" in course -> {
                steps += NextStepRecommendation(
                    title = "Plan NAPS Paid Apprenticeship + Railway/PSU Prep",
                    description = "ITI + 1-year Railway/PSU apprenticeship boosts permanent Technician & ALP selection.",
                    actionTarget = "CAREERS"
                )
                steps += NextStepRecommendation(
                    title = "Explore Diploma 2nd-Year Lateral Entry",
                    description = "You can also upgrade an ITI trade directly into 2nd-year Polytechnic Diploma.",
                    actionTarget = "EXPLORE"
                )
            }
            "puc" in stage.lowercase() -> {
                steps += NextStepRecommendation(
                    title = "Lock Your Target Entrance Exams",
                    description = "Track KCET, NEET, JEE, NIFT/NID, CUET, CA Foundation, CLAT or NDA deadlines & weekly goals.",
                    actionTarget = "EXAMS"
                )
                steps += NextStepRecommendation(
                    title = "Shortlist 5–10 Colleges in Discover",
                    description = "Compare government & private fees, cut-offs, hostels and scholarships side-by-side.",
                    actionTarget = "DISCOVER"
                )
            }
            else -> {
                steps += NextStepRecommendation(
                    title = "Set Your Target Job & Close Skill Gaps",
                    description = "Pick a Passion, Government, or Private role in Careers to auto-generate your exam & skill checklist.",
                    actionTarget = "CAREERS"
                )
                steps += NextStepRecommendation(
                    title = "Track Weekly Study & Application Goals",
                    description = "Keep your daily study streak alive in Planner with optional reminders.",
                    actionTarget = "PLANNER"
                )
            }
        }

        if (state.targetJobId.isBlank() && chosenPassions.isEmpty()) {
            steps += NextStepRecommendation(
                title = "Pick Your Passion or Target Job",
                description = "Choose Police/IPS, IAS, Forest Officer, Engineer, Doctor, Fashion Designer, Business, or Teacher.",
                actionTarget = "CAREERS"
            )
        }
        return steps.take(3)
    }

    fun matchingJobsForStudent(state: LocalStudentState): List<CareerJobProfile> {
        val course = state.courseOrStream.lowercase()
        val interests = state.interests
        val goal = state.careerGoal
        val passionJobIds = state.passionChoices.flatMap { passionById(it)?.jobIds.orEmpty() }.toSet()

        return jobs.sortedByDescending { job ->
            var score = 0
            if (job.id in passionJobIds) score += 60
            if (goal == "GOVERNMENT_JOB" && job.sector == JobSector.GOVERNMENT) score += 25
            if (goal == "PRIVATE_JOB" && job.sector == JobSector.PRIVATE) score += 25
            if (goal in job.goalTags) score += 15
            if (course.isNotBlank() && job.courseTags.any { tag ->
                    course.contains(tag.lowercase()) || tag.lowercase().contains(course)
                }) score += 35
            score += job.interestTags.count { it in interests } * 18
            score += (job.demandScore / 10)
            score
        }
    }

    fun matchingSkillsForStudent(state: LocalStudentState): List<CareerSkillDetail> {
        val targetJob = jobById(state.targetJobId)
        val interests = state.interests
        val course = state.courseOrStream.lowercase()
        val passionSkillIds = state.passionChoices.flatMap { passionById(it)?.skillsNeeded.orEmpty() }.toSet()

        return skills.sortedByDescending { skill ->
            var score = 0
            if (targetJob != null && skill.id in targetJob.topSkillIds) score += 50
            if (skill.id in passionSkillIds) score += 45
            score += skill.interestTags.count { it in interests } * 20
            if ("eee" in course || "electrical" in course) {
                if (skill.field == "Electrical / EEE") score += 25
            }
            if ("cse" in course || "pcmc" in course || "computer" in course || "bca" in course) {
                if (skill.field == "Software & AI") score += 25
            }
            if ("mech" in course || "auto" in course || "fitter" in course) {
                if (skill.field == "Mechanical & Core") score += 25
            }
            if ("comm" in course || "ca" in course || "bba" in course || "bcom" in course) {
                if (skill.field == "Commerce & Finance" || skill.field == "Business & Entrepreneurship") score += 25
            }
            if ("pcmb" in course || "med" in course || "bio" in course) {
                if (skill.field == "Healthcare & Science") score += 25
            }
            if ("fashion" in course || "design" in course || "adft" in course) {
                if (skill.field == "Fashion & Design") score += 30
            }
            if ("arts" in course) {
                if (skill.field == "Public Service & Law" || skill.field == "Teaching & Academia") score += 20
            }
            if (skill.id !in state.completedSkillIds) score += 5
            score
        }
    }

    fun matchingExamsForStudent(state: LocalStudentState): List<ExamInfo> {
        val targetJob = jobById(state.targetJobId)
        val course = state.courseOrStream.lowercase()
        val stage = state.currentStage.lowercase()
        val goal = state.careerGoal
        val passionExamIds = state.passionChoices.flatMap { passionById(it)?.examIds.orEmpty() }.toSet()

        return ExamsAndResourcesData.exams.sortedByDescending { exam ->
            var score = 0
            if (targetJob != null && exam.id in targetJob.requiredExamIds) score += 60
            if (exam.id in passionExamIds) score += 50
            if (goal == "GOVERNMENT_JOB" && "GOVERNMENT_JOB" in exam.goalTags) score += 25
            if ("diploma" in stage || "diploma" in course) {
                if ("Diploma" in exam.routeTags) score += 35
            }
            if ("puc" in stage || "10th" in stage) {
                if ("PUC Science" in exam.routeTags && ("pcm" in course || "science" in course || course.isBlank())) score += 30
                if ("PUC Commerce/Arts" in exam.routeTags && ("comm" in course || "arts" in course)) score += 30
            }
            if ("degree" in stage || "post" in stage || "working" in stage) {
                if ("Graduates" in exam.routeTags) score += 30
            }
            if (exam.id in state.preparingExamIds) score += 10
            score
        }
    }
}
