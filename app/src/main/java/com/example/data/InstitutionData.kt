package com.example.data

enum class InstitutionType(val label: String) {
    GOVERNMENT("Government"),
    AIDED("Aided"),
    PRIVATE("Private"),
    DEEMED("Deemed"),
    AUTONOMOUS("Autonomous")
}

enum class InstitutionLevel(val label: String) {
    SCHOOL("School"),
    PUC("PUC"),
    DIPLOMA("Diploma"),
    ITI("ITI"),
    UG("UG"),
    PG("PG")
}

data class CourseOffering(
    val name: String,
    val duration: String,
    val intake: Int,
    val eligibility: String,
    val entranceExam: String,
    val cutoffTrend: String
)

data class FeeBreakdown(
    val tuitionPerYearInr: Int,
    val hostelPerYearInr: Int,
    val examFeePerYearInr: Int,
    val otherFeePerYearInr: Int,
    val scholarshipsNote: String
)

data class SyllabusSection(
    val groupTitle: String,
    val subjects: List<String>
)

data class Institution(
    val id: String,
    val name: String,
    val state: String,
    val district: String,
    val city: String,
    val type: InstitutionType,
    val levels: List<InstitutionLevel>,
    val boardOrAffiliation: String,
    val streams: List<String>,
    val establishedYear: Int,
    val address: String,
    val website: String,
    val phone: String,
    val accreditation: String,
    val nirfRank: Int,
    val minFeeInr: Int,
    val maxFeeInr: Int,
    val rating: Double,
    val googleRefRating: Double?,
    val hostelAvailable: Boolean,
    val medium: String,
    val latitude: Double,
    val longitude: Double,
    val source: String,
    val lastUpdated: String,
    val topCourses: List<String>,
    val syllabusSections: List<SyllabusSection>,
    val courses: List<CourseOffering>,
    val feeBreakdown: FeeBreakdown,
    val placementsSummary: String,
    val facilities: List<String>,
    val admissionSteps: List<String>
)

object InstitutionData {
    val sampleInstitutions: List<Institution> = listOf(
        Institution(
            id = "govt_pu_malleshwaram",
            name = "Government PU College, Malleswaram",
            state = "Karnataka",
            district = "Bengaluru Urban",
            city = "Bengaluru",
            type = InstitutionType.GOVERNMENT,
            levels = listOf(InstitutionLevel.PUC),
            boardOrAffiliation = "Karnataka DPUE (State)",
            streams = listOf("Science", "Commerce", "Arts", "Computer", "Electronics"),
            establishedYear = 1954,
            address = "18th Cross, Malleswaram, Bengaluru 560012",
            website = "https://pue.karnataka.gov.in",
            phone = "080-23341819",
            accreditation = "Karnataka Dept of Pre-University Education",
            nirfRank = 0,
            minFeeInr = 2200,
            maxFeeInr = 4500,
            rating = 4.5,
            googleRefRating = 4.4,
            hostelAvailable = false,
            medium = "English / Kannada",
            latitude = 13.0068,
            longitude = 77.5698,
            source = "Karnataka DPUE / SATS",
            lastUpdated = "2026-11-10",
            topCourses = listOf("PCMB", "PCMC", "CEBA", "HEPS"),
            syllabusSections = listOf(
                SyllabusSection("PUC Science (PCMB/PCMC)", listOf("Physics", "Chemistry", "Mathematics", "Biology / Computer Science", "English", "Kannada / Sanskrit")),
                SyllabusSection("PUC Commerce (CEBA)", listOf("Computer Science", "Economics", "Business Studies", "Accountancy")),
                SyllabusSection("PUC Arts (HEPS)", listOf("History", "Economics", "Political Science", "Sociology"))
            ),
            courses = listOf(
                CourseOffering("1st & 2nd PUC Science (PCMB/PCMC)", "2 Years", 320, "10th SSLC / CBSE Pass", "Merit (10th Marks)", "Govt quota ~82%+ in PCMB/PCMC"),
                CourseOffering("1st & 2nd PUC Commerce", "2 Years", 240, "10th Pass", "Merit (10th Marks)", "70%+ typical cutoff"),
                CourseOffering("1st & 2nd PUC Arts", "2 Years", 160, "10th Pass", "Merit (10th Marks)", "Open merit")
            ),
            feeBreakdown = FeeBreakdown(
                tuitionPerYearInr = 1800,
                hostelPerYearInr = 0,
                examFeePerYearInr = 650,
                otherFeePerYearInr = 950,
                scholarshipsNote = "Karnataka SSP Post-Matric & Vidyasiri eligible; SC/ST/OBC tuition waivers."
            ),
            placementsSummary = "Strong PUC board toppers and KCET/NEET qualifiers entering top Karnataka engineering & medical colleges.",
            facilities = listOf("Science Labs", "Computer Lab", "Library", "NSS Unit", "Scholarship Cell"),
            admissionSteps = listOf(
                "Collect or download admission form after SSLC/CBSE 10th results.",
                "Submit 10th marks card, TC, caste/income certificate (if applicable) & SATS ID.",
                "Verify merit list at college notice board and pay govt-prescribed fee."
            )
        ),
        Institution(
            id = "mount_carmel_pu_blr",
            name = "Mount Carmel PU College",
            state = "Karnataka",
            district = "Bengaluru Urban",
            city = "Bengaluru",
            type = InstitutionType.AIDED,
            levels = listOf(InstitutionLevel.PUC),
            boardOrAffiliation = "Karnataka DPUE (State)",
            streams = listOf("Science", "Commerce", "Arts", "Computer", "Electronics"),
            establishedYear = 1948,
            address = "58 Palace Road, Vasanth Nagar, Bengaluru 560052",
            website = "https://mccblr.edu.in",
            phone = "080-22261759",
            accreditation = "DPUE Aided Institution",
            nirfRank = 0,
            minFeeInr = 18000,
            maxFeeInr = 45000,
            rating = 4.6,
            googleRefRating = 4.5,
            hostelAvailable = true,
            medium = "English",
            latitude = 12.9896,
            longitude = 77.5888,
            source = "Karnataka DPUE Directory",
            lastUpdated = "2026-10-24",
            topCourses = listOf("PCMB", "PCMC", "PCME", "CEBA", "HEPS"),
            syllabusSections = listOf(
                SyllabusSection("PUC Science Combinations", listOf("PCMB", "PCMC", "PCME", "PCMS")),
                SyllabusSection("PUC Commerce & Humanities", listOf("CEBA", "HEBA", "MSBA", "HEPS", "PEPS"))
            ),
            courses = listOf(
                CourseOffering("PUC Science", "2 Years", 480, "10th Pass", "Merit + Interview", "85%+ in Maths & Science"),
                CourseOffering("PUC Commerce", "2 Years", 400, "10th Pass", "Merit", "80%+ typical cutoff")
            ),
            feeBreakdown = FeeBreakdown(
                tuitionPerYearInr = 24000,
                hostelPerYearInr = 65000,
                examFeePerYearInr = 1200,
                otherFeePerYearInr = 4500,
                scholarshipsNote = "Aided seats have govt-capped fees; Karnataka SSP & merit aid available."
            ),
            placementsSummary = "Consistent state ranks in PUC Commerce, Arts & Science with top CUET/KCET outcomes.",
            facilities = listOf("Modern Labs", "Auditorium", "Hostel", "Sports Complex", "Counseling Center"),
            admissionSteps = listOf(
                "Apply online via official portal immediately after 10th results.",
                "Upload marks sheet and attend document verification.",
                "Confirm seat within merit round deadline."
            )
        ),
        Institution(
            id = "gpt_bengaluru",
            name = "Government Polytechnic, Bengaluru",
            state = "Karnataka",
            district = "Bengaluru Urban",
            city = "Bengaluru",
            type = InstitutionType.GOVERNMENT,
            levels = listOf(InstitutionLevel.DIPLOMA),
            boardOrAffiliation = "DTE Karnataka / AICTE",
            streams = listOf("Diploma", "Computer", "Electronics", "Mechanical", "Civil", "EEE"),
            establishedYear = 1946,
            address = "SJP Campus, K.R. Circle, Bengaluru 560001",
            website = "https://dtek.karnataka.gov.in",
            phone = "080-22223542",
            accreditation = "AICTE Approved / NBA Accredited Programs",
            nirfRank = 0,
            minFeeInr = 4500,
            maxFeeInr = 7800,
            rating = 4.4,
            googleRefRating = 4.3,
            hostelAvailable = true,
            medium = "English",
            latitude = 12.9762,
            longitude = 77.5867,
            source = "DTE Karnataka / AICTE",
            lastUpdated = "2026-11-15",
            topCourses = listOf("Diploma CSE", "Diploma ECE", "Diploma Mechanical", "Diploma Civil"),
            syllabusSections = listOf(
                SyllabusSection("Sem 1–2 (Foundation)", listOf("Engineering Mathematics", "Applied Science", "Engineering Drawing", "Workshop Practice", "IT Skills")),
                SyllabusSection("Sem 3–4 (Core)", listOf("Core Branch Labs", "Data Structures / Thermodynamics / Surveying", "Mini Project")),
                SyllabusSection("Sem 5–6 (Industry)", listOf("Specialization Electives", "In-Plant Internship", "Capstone Project & DCET Prep"))
            ),
            courses = listOf(
                CourseOffering("Diploma in Computer Science", "3 Years", 60, "10th Pass (35%+)", "DTE Merit Counselling", "88%+ SSLC marks for GM"),
                CourseOffering("Diploma in Mechanical / Civil / EEE / ECE", "3 Years", 240, "10th Pass (35%+)", "DTE Merit Counselling", "70–84% SSLC marks")
            ),
            feeBreakdown = FeeBreakdown(
                tuitionPerYearInr = 4200,
                hostelPerYearInr = 18000,
                examFeePerYearInr = 1100,
                otherFeePerYearInr = 1200,
                scholarshipsNote = "SSP Post-Matric, Vidyasiri hostel aid, and AICTE Pragati/Saksham scholarships applicable."
            ),
            placementsSummary = "Top DCET ranks into RVCE/BMSCE/UVCE plus direct placements in Bosch, Toyota, BEL & L&T.",
            facilities = listOf("Central Workshops", "CNC & CAD Lab", "Govt Hostel", "Library", "Placement Cell"),
            admissionSteps = listOf(
                "Register on Karnataka DTE Polytechnic Admission portal.",
                "Verify documents at nodal polytechnic center.",
                "Lock branch preferences and report after seat allotment."
            )
        ),
        Institution(
            id = "kpt_mangalore",
            name = "Karnataka (Govt.) Polytechnic, Mangaluru",
            state = "Karnataka",
            district = "Dakshina Kannada",
            city = "Mangaluru",
            type = InstitutionType.GOVERNMENT,
            levels = listOf(InstitutionLevel.DIPLOMA),
            boardOrAffiliation = "DTE Karnataka / AICTE",
            streams = listOf("Diploma", "Computer", "Mechanical", "Civil", "EEE", "Automobile"),
            establishedYear = 1946,
            address = "Kadri Hills, Mangaluru 575004",
            website = "https://gpt.karnataka.gov.in/kptmangalore",
            phone = "0824-2211636",
            accreditation = "AICTE Approved",
            nirfRank = 0,
            minFeeInr = 4400,
            maxFeeInr = 7500,
            rating = 4.5,
            googleRefRating = 4.4,
            hostelAvailable = true,
            medium = "English",
            latitude = 12.8855,
            longitude = 74.8559,
            source = "DTE Karnataka / AICTE",
            lastUpdated = "2026-11-05",
            topCourses = listOf("Diploma Automobile", "Diploma CSE", "Diploma Mechanical", "Diploma EEE"),
            syllabusSections = listOf(
                SyllabusSection("Sem 1–2", listOf("Engg Maths", "Basic Electronics", "CAD Drafting", "Communication Skills")),
                SyllabusSection("Sem 3–6", listOf("Polymer/Auto/CSE Core Labs", "Industrial Internship", "Final Project"))
            ),
            courses = listOf(
                CourseOffering("Diploma in Automobile / Mechanical", "3 Years", 120, "10th Pass", "DTE Counselling", "72–82% SSLC"),
                CourseOffering("Diploma in CSE / EEE / Civil", "3 Years", 180, "10th Pass", "DTE Counselling", "75–88% SSLC")
            ),
            feeBreakdown = FeeBreakdown(
                tuitionPerYearInr = 4200,
                hostelPerYearInr = 16000,
                examFeePerYearInr = 1000,
                otherFeePerYearInr = 1100,
                scholarshipsNote = "Full SSP & AICTE Pragati/Saksham scholarship support."
            ),
            placementsSummary = "High placement rate with MRPL, Infosys BPM, Toyoda, and strong DCET lateral-entry record.",
            facilities = listOf("Auto Overhaul Bay", "Maker Space", "Hostel", "Sports Ground"),
            admissionSteps = listOf(
                "Apply via Karnataka DTE Polytechnic portal.",
                "Upload SSLC marks card & reservation certificates.",
                "Confirm allotment and pay fee online."
            )
        ),
        Institution(
            id = "govt_iti_hosur_blr",
            name = "Government ITI, Hosur Road",
            state = "Karnataka",
            district = "Bengaluru Urban",
            city = "Bengaluru",
            type = InstitutionType.GOVERNMENT,
            levels = listOf(InstitutionLevel.ITI),
            boardOrAffiliation = "NCVT / DET Karnataka",
            streams = listOf("ITI", "Electrician", "Fitter", "COPA", "Electronics"),
            establishedYear = 1958,
            address = "Dairy Circle, Hosur Road, Bengaluru 560029",
            website = "https://itiadmission.karnataka.gov.in",
            phone = "080-26681234",
            accreditation = "DGT / NCVT Graded (Tata Tech Upgraded Labs)",
            nirfRank = 0,
            minFeeInr = 1200,
            maxFeeInr = 2800,
            rating = 4.4,
            googleRefRating = 4.2,
            hostelAvailable = true,
            medium = "Kannada / English",
            latitude = 12.9365,
            longitude = 77.6032,
            source = "NCVT MIS / Karnataka DET",
            lastUpdated = "2026-11-12",
            topCourses = listOf("Electrician", "Fitter", "COPA", "Electronics Mechanic", "Welder"),
            syllabusSections = listOf(
                SyllabusSection("Trade Practical (70%)", listOf("Wiring / Machining / CNC / Soldering / Coding")),
                SyllabusSection("Trade Theory & Employability", listOf("Workshop Calculation", "Engineering Drawing", "Employability Skills", "Safety"))
            ),
            courses = listOf(
                CourseOffering("Electrician / Fitter / Electronics Mechanic", "2 Years", 160, "10th Pass", "DET Merit", "60–75% SSLC"),
                CourseOffering("COPA / Welder", "1 Year", 80, "10th Pass", "DET Merit", "55%+ SSLC")
            ),
            feeBreakdown = FeeBreakdown(
                tuitionPerYearInr = 1200,
                hostelPerYearInr = 12000,
                examFeePerYearInr = 500,
                otherFeePerYearInr = 600,
                scholarshipsNote = "Zero/minimal tuition; monthly stipend during NAPS apprenticeship."
            ),
            placementsSummary = "Direct campus apprenticeship drives by Bosch, HAL, BEL, BHEL, Toyota & Tata Motors.",
            facilities = listOf("Industry 4.0 CNC Lab", "EV Training Bay", "Hostel", "Placement Desk"),
            admissionSteps = listOf(
                "Register on Karnataka ITI Admission portal after 10th results.",
                "Select preferred government ITI and trade choices.",
                "Verify SSLC card & join within round deadline."
            )
        ),
        Institution(
            id = "nps_indiranagar",
            name = "National Public School, Indiranagar",
            state = "Karnataka",
            district = "Bengaluru Urban",
            city = "Bengaluru",
            type = InstitutionType.PRIVATE,
            levels = listOf(InstitutionLevel.SCHOOL),
            boardOrAffiliation = "CBSE",
            streams = listOf("Science", "Commerce", "Computer"),
            establishedYear = 1982,
            address = "12 A Main, HAL 2nd Stage, Indiranagar, Bengaluru 560008",
            website = "https://npsinr.com",
            phone = "080-25280611",
            accreditation = "CBSE Senior Secondary Affiliated",
            nirfRank = 0,
            minFeeInr = 115000,
            maxFeeInr = 155000,
            rating = 4.7,
            googleRefRating = 4.4,
            hostelAvailable = false,
            medium = "English",
            latitude = 12.9718,
            longitude = 77.6412,
            source = "UDISE+ / CBSE Directory",
            lastUpdated = "2026-10-18",
            topCourses = listOf("CBSE Class 1–10", "Class 11–12 Science", "Class 11–12 Commerce"),
            syllabusSections = listOf(
                SyllabusSection("Class 9–10 (CBSE)", listOf("Mathematics Standard", "Science", "Social Science", "English", "2nd Language", "AI / IT Skill")),
                SyllabusSection("Class 11–12 (CBSE)", listOf("Physics, Chemistry, Maths, Bio/CS", "Accountancy, Business, Economics"))
            ),
            courses = listOf(
                CourseOffering("Class 11–12 CBSE Science & Commerce", "2 Years", 180, "Class 10 Board Pass", "School Admission Assessment", "90%+ board score typical")
            ),
            feeBreakdown = FeeBreakdown(
                tuitionPerYearInr = 135000,
                hostelPerYearInr = 0,
                examFeePerYearInr = 3500,
                otherFeePerYearInr = 10000,
                scholarshipsNote = "RTE / Merit academic awards as per school policy."
            ),
            placementsSummary = "Strong national track record in JEE Advanced, NEET, CUET, SAT & Olympiad selections.",
            facilities = listOf("STEM Innovation Lab", "Library", "Sports Courts", "Counseling"),
            admissionSteps = listOf(
                "Submit online registration in Dec–Feb or post-10th window.",
                "Appear for interaction / aptitude assessment.",
                "Complete fee & TC submission."
            )
        ),
        Institution(
            id = "rvce_bengaluru",
            name = "R.V. College of Engineering (RVCE)",
            state = "Karnataka",
            district = "Bengaluru Urban",
            city = "Bengaluru",
            type = InstitutionType.AUTONOMOUS,
            levels = listOf(InstitutionLevel.UG, InstitutionLevel.PG),
            boardOrAffiliation = "VTU Belagavi (Autonomous)",
            streams = listOf("Computer", "Electronics", "Mechanical", "Civil", "EEE"),
            establishedYear = 1963,
            address = "Mysore Road, RV Vidyaniketan Post, Bengaluru 560059",
            website = "https://rvce.edu.in",
            phone = "080-68188100",
            accreditation = "NAAC A+ / NBA Accredited",
            nirfRank = 99,
            minFeeInr = 107000,
            maxFeeInr = 285000,
            rating = 4.7,
            googleRefRating = 4.6,
            hostelAvailable = true,
            medium = "English",
            latitude = 12.9237,
            longitude = 77.4987,
            source = "KEA / NIRF / AICTE",
            lastUpdated = "2026-11-20",
            topCourses = listOf("B.E. CSE", "B.E. AI & ML", "B.E. ECE", "B.E. Mechanical"),
            syllabusSections = listOf(
                SyllabusSection("B.E. Sem 1–2 (Autonomous)", listOf("Engineering Maths", "C/Python Programming", "Physics/Chemistry Cycle", "Design Thinking")),
                SyllabusSection("B.E. Sem 3–8", listOf("Core Specialization", "Minor/Honors Track", "Global Industry Internship", "Capstone Project"))
            ),
            courses = listOf(
                CourseOffering("B.E. Computer Science / AI & ML", "4 Years", 240, "2nd PUC PCM + KCET/COMEDK or Diploma + DCET", "KCET / COMEDK / DCET", "KCET < 450 (GM); DCET < 120"),
                CourseOffering("B.E. ECE / EEE / Mechanical / Civil", "4 Years", 600, "2nd PUC PCM or Diploma", "KCET / COMEDK / DCET", "KCET 1,200–18,000")
            ),
            feeBreakdown = FeeBreakdown(
                tuitionPerYearInr = 107492,
                hostelPerYearInr = 115000,
                examFeePerYearInr = 3500,
                otherFeePerYearInr = 15000,
                scholarshipsNote = "KEA KCET govt-quota fee applies to merit seats; SSP & SNQ (tuition waiver) available."
            ),
            placementsSummary = "90%+ placement rate; median package ~10–12 LPA across top tech and core firms.",
            facilities = listOf("Research Centers", "EV & Formula Club", "Hostels", "Metro Connectivity", "Incubation Hub"),
            admissionSteps = listOf(
                "Appear for KCET (or DCET for Diploma lateral entry) / COMEDK UGET.",
                "Participate in KEA option entry and select RVCE branches.",
                "Report with allotment order and original certificates."
            )
        ),
        Institution(
            id = "nitk_surathkal",
            name = "NITK Surathkal (National Institute of Technology Karnataka)",
            state = "Karnataka",
            district = "Dakshina Kannada",
            city = "Mangaluru",
            type = InstitutionType.GOVERNMENT,
            levels = listOf(InstitutionLevel.UG, InstitutionLevel.PG),
            boardOrAffiliation = "Institute of National Importance",
            streams = listOf("Computer", "Electronics", "Mechanical", "Civil", "EEE"),
            establishedYear = 1960,
            address = "NH 66, Srinivasnagar, Surathkal, Mangaluru 575025",
            website = "https://nitk.ac.in",
            phone = "0824-2474000",
            accreditation = "MoE INI / NBA",
            nirfRank = 17,
            minFeeInr = 62500,
            maxFeeInr = 165000,
            rating = 4.9,
            googleRefRating = 4.7,
            hostelAvailable = true,
            medium = "English",
            latitude = 13.0108,
            longitude = 74.7943,
            source = "NIRF / JoSAA",
            lastUpdated = "2026-11-25",
            topCourses = listOf("B.Tech CSE", "B.Tech IT", "B.Tech ECE", "B.Tech Mechanical"),
            syllabusSections = listOf(
                SyllabusSection("B.Tech Year 1–4", listOf("Core Sciences & Computing", "Departmental Core", "Open Electives", "B.Tech Thesis"))
            ),
            courses = listOf(
                CourseOffering("B.Tech Engineering Branches", "4 Years", 900, "12th / 2nd PUC 75%+ & JEE Main", "JEE Main (JoSAA)", "50% Karnataka Home State quota; CSE < 2,100 JEE rank")
            ),
            feeBreakdown = FeeBreakdown(
                tuitionPerYearInr = 125000,
                hostelPerYearInr = 45000,
                examFeePerYearInr = 4000,
                otherFeePerYearInr = 8000,
                scholarshipsNote = "100% tuition fee waiver for SC/ST/PwD & family income < 1 LPA; 2/3 waiver for 1–5 LPA."
            ),
            placementsSummary = "93%+ placement; average 14+ LPA with top global tech, quant & core recruiters.",
            facilities = listOf("Private Beach Campus", "Supercomputing Lab", "Hostels", "Central Library", "Sports Complex"),
            admissionSteps = listOf(
                "Qualify JEE Main with high percentile.",
                "Apply through JoSAA counselling (Karnataka Home State quota available).",
                "Verify documents and confirm campus reporting."
            )
        ),
        Institution(
            id = "sjce_mysuru",
            name = "JSS Science & Technology University (SJCE Mysuru)",
            state = "Karnataka",
            district = "Mysuru",
            city = "Mysuru",
            type = InstitutionType.PRIVATE,
            levels = listOf(InstitutionLevel.UG, InstitutionLevel.PG),
            boardOrAffiliation = "JSS STU (Aided / University)",
            streams = listOf("Computer", "Electronics", "Mechanical", "Civil"),
            establishedYear = 1963,
            address = "Manasagangothri, Mysuru 570006",
            website = "https://jssstuniv.in",
            phone = "0821-2548285",
            accreditation = "NAAC A+ / NBA",
            nirfRank = 151,
            minFeeInr = 42000,
            maxFeeInr = 240000,
            rating = 4.6,
            googleRefRating = 4.5,
            hostelAvailable = true,
            medium = "English",
            latitude = 12.3133,
            longitude = 76.6134,
            source = "KEA / UGC / NIRF",
            lastUpdated = "2026-11-12",
            topCourses = listOf("B.E. CSE", "B.E. ISE", "B.E. ECE", "B.E. Polymer Tech"),
            syllabusSections = listOf(
                SyllabusSection("B.E. Sem 1–8", listOf("Programming & DSA", "Digital Systems", "Machine Learning", "Industry Project"))
            ),
            courses = listOf(
                CourseOffering("B.E. Programs (Aided & Unaided)", "4 Years", 780, "2nd PUC PCM or Diploma", "KCET / COMEDK / DCET", "KCET CSE < 2,200 (GM)")
            ),
            feeBreakdown = FeeBreakdown(
                tuitionPerYearInr = 45000,
                hostelPerYearInr = 78000,
                examFeePerYearInr = 3000,
                otherFeePerYearInr = 9000,
                scholarshipsNote = "Govt-aided seats available at ~45k/yr through KEA KCET/DCET."
            ),
            placementsSummary = "Strong Mysuru tech & core placements (Cisco, HPE, Bosch, Mercedes-Benz R&D).",
            facilities = listOf("102-Acre Green Campus", "STEP Incubation", "Hostels", "Library"),
            admissionSteps = listOf(
                "Qualify KCET / DCET / COMEDK.",
                "Select Aided or University seat code in KEA option entry.",
                "Report at Mysuru campus."
            )
        ),
        Institution(
            id = "kle_tech_hubballi",
            name = "KLE Technological University (BVB), Hubballi",
            state = "Karnataka",
            district = "Dharwad",
            city = "Hubballi",
            type = InstitutionType.PRIVATE,
            levels = listOf(InstitutionLevel.UG, InstitutionLevel.PG),
            boardOrAffiliation = "State Private University / UGC",
            streams = listOf("Computer", "Electronics", "Mechanical", "Civil", "Automobile"),
            establishedYear = 1947,
            address = "Vidyanagar, Hubballi 580031",
            website = "https://kletech.ac.in",
            phone = "0836-2378300",
            accreditation = "NAAC A+ / NBA",
            nirfRank = 152,
            minFeeInr = 107000,
            maxFeeInr = 260000,
            rating = 4.5,
            googleRefRating = 4.4,
            hostelAvailable = true,
            medium = "English",
            latitude = 15.3692,
            longitude = 75.1217,
            source = "KEA / UGC / NIRF",
            lastUpdated = "2026-11-08",
            topCourses = listOf("B.E. CSE", "B.E. Automation & Robotics", "B.E. ECE", "B.Arch"),
            syllabusSections = listOf(
                SyllabusSection("B.E. Curriculum", listOf("Social Innovation", "Engineering Exploration", "Core Specialization", "Capstone"))
            ),
            courses = listOf(
                CourseOffering("B.E. / B.Arch", "4–5 Years", 960, "2nd PUC PCM or Diploma", "KCET / COMEDK / DCET / NATA", "KCET CSE < 6,000")
            ),
            feeBreakdown = FeeBreakdown(
                tuitionPerYearInr = 107492,
                hostelPerYearInr = 82000,
                examFeePerYearInr = 3500,
                otherFeePerYearInr = 12000,
                scholarshipsNote = "KEA KCET/DCET merit seats and North Karnataka foundation scholarships."
            ),
            placementsSummary = "Leading North Karnataka engineering hub with Mercedes-Benz, Lam Research, Amazon & Bosch.",
            facilities = listOf("Robotics FabLab", "Hostels", "Startup Park", "Sports Arena"),
            admissionSteps = listOf(
                "Qualify KCET, DCET, COMEDK or NATA.",
                "Participate in KEA counselling.",
                "Verify certificates in Hubballi."
            )
        ),
        Institution(
            id = "iisc_bengaluru",
            name = "Indian Institute of Science (IISc), Bengaluru",
            state = "Karnataka",
            district = "Bengaluru Urban",
            city = "Bengaluru",
            type = InstitutionType.GOVERNMENT,
            levels = listOf(InstitutionLevel.UG, InstitutionLevel.PG),
            boardOrAffiliation = "Institute of Eminence (MoE)",
            streams = listOf("Science", "Computer", "Electronics"),
            establishedYear = 1909,
            address = "CV Raman Rd, Bengaluru 560012",
            website = "https://iisc.ac.in",
            phone = "080-22932004",
            accreditation = "NAAC A++ / NIRF #1 University",
            nirfRank = 1,
            minFeeInr = 10000,
            maxFeeInr = 35000,
            rating = 4.9,
            googleRefRating = 4.8,
            hostelAvailable = true,
            medium = "English",
            latitude = 13.0219,
            longitude = 77.5671,
            source = "NIRF / IISc Admissions",
            lastUpdated = "2026-11-28",
            topCourses = listOf("B.Sc (Research)", "B.Tech Mathematics & Computing", "M.Tech / PhD"),
            syllabusSections = listOf(
                SyllabusSection("UG Core", listOf("Physics, Chemistry, Maths, Biology", "Computing & Engineering Foundations", "Undergraduate Research Thesis"))
            ),
            courses = listOf(
                CourseOffering("4-Year B.Sc (Research) / B.Tech MnC", "4 Years", 190, "12th / 2nd PUC PCM", "IAT / JEE Advanced", "Top 0.5% national rank")
            ),
            feeBreakdown = FeeBreakdown(
                tuitionPerYearInr = 10000,
                hostelPerYearInr = 32000,
                examFeePerYearInr = 2000,
                otherFeePerYearInr = 4500,
                scholarshipsNote = "Full tuition waivers and monthly INSPIRE/institute fellowships."
            ),
            placementsSummary = "World-class research careers, PhDs at top global universities, and deep-tech R&D offers.",
            facilities = listOf("JRD Tata Library", "Supercomputers", "Cleanrooms", "Hostels", "Botanical Campus"),
            admissionSteps = listOf(
                "Appear for IISER Aptitude Test (IAT) or JEE Advanced.",
                "Submit IISc UG online application before deadline.",
                "Attend counselling based on merit list."
            )
        ),
        Institution(
            id = "iit_bombay",
            name = "IIT Bombay (Indian Institute of Technology Bombay)",
            state = "Maharashtra",
            district = "Mumbai Suburban",
            city = "Mumbai",
            type = InstitutionType.GOVERNMENT,
            levels = listOf(InstitutionLevel.UG, InstitutionLevel.PG),
            boardOrAffiliation = "Institute of National Importance",
            streams = listOf("Computer", "Electronics", "Mechanical", "Civil", "EEE"),
            establishedYear = 1958,
            address = "Powai, Mumbai, Maharashtra 400076",
            website = "https://iitb.ac.in",
            phone = "022-25722545",
            accreditation = "MoE INI / NIRF Top 3 Engg",
            nirfRank = 3,
            minFeeInr = 25000,
            maxFeeInr = 230000,
            rating = 4.9,
            googleRefRating = 4.7,
            hostelAvailable = true,
            medium = "English",
            latitude = 19.1334,
            longitude = 72.9133,
            source = "NIRF / JoSAA",
            lastUpdated = "2026-11-22",
            topCourses = listOf("B.Tech CSE", "B.Tech Electrical", "B.Tech Mechanical", "B.Des"),
            syllabusSections = listOf(
                SyllabusSection("B.Tech Core", listOf("Calculus, Linear Algebra", "CS101", "Department Core", "Honors & Minors"))
            ),
            courses = listOf(
                CourseOffering("B.Tech / B.Des", "4 Years", 1360, "12th 75%+ & JEE Advanced / UCEED", "JEE Advanced / UCEED", "CSE < AIR 70")
            ),
            feeBreakdown = FeeBreakdown(
                tuitionPerYearInr = 200000,
                hostelPerYearInr = 45000,
                examFeePerYearInr = 4000,
                otherFeePerYearInr = 12000,
                scholarshipsNote = "Full tuition fee remission for SC/ST/PwD and income < 1 LPA."
            ),
            placementsSummary = "India's premier engineering & startup ecosystem with global tech & core placements.",
            facilities = listOf("SINE Incubator", "Hostels", "Olympic Pool", "Central Library"),
            admissionSteps = listOf(
                "Qualify JEE Main, then clear JEE Advanced (or UCEED for B.Des).",
                "Participate in JoSAA counselling."
            )
        ),
        Institution(
            id = "aiims_new_delhi",
            name = "AIIMS New Delhi",
            state = "Delhi",
            district = "New Delhi",
            city = "New Delhi",
            type = InstitutionType.GOVERNMENT,
            levels = listOf(InstitutionLevel.UG, InstitutionLevel.PG),
            boardOrAffiliation = "Autonomous INI / NMC",
            streams = listOf("Science"),
            establishedYear = 1956,
            address = "Sri Aurobindo Marg, Ansari Nagar, New Delhi 110029",
            website = "https://aiims.edu",
            phone = "011-26588500",
            accreditation = "NMC / NIRF #1 Medical",
            nirfRank = 1,
            minFeeInr = 1600,
            maxFeeInr = 6500,
            rating = 4.9,
            googleRefRating = 4.6,
            hostelAvailable = true,
            medium = "English",
            latitude = 28.5672,
            longitude = 77.2100,
            source = "NMC / NIRF / MCC",
            lastUpdated = "2026-11-20",
            topCourses = listOf("MBBS", "B.Sc (Hons) Nursing", "MD/MS"),
            syllabusSections = listOf(
                SyllabusSection("MBBS Phases", listOf("Anatomy, Physiology, Biochemistry", "Pathology, Pharmacology", "Medicine, Surgery, Pediatrics + Internship"))
            ),
            courses = listOf(
                CourseOffering("MBBS", "5.5 Years", 132, "12th PCB 60%+ & NEET UG", "NEET UG (MCC All India)", "Top 50 NEET AIR for UR")
            ),
            feeBreakdown = FeeBreakdown(
                tuitionPerYearInr = 1628,
                hostelPerYearInr = 4200,
                examFeePerYearInr = 1000,
                otherFeePerYearInr = 1200,
                scholarshipsNote = "Subsidized central govt fees (~Rs 6,000 for entire 5.5 yr tuition+hostel)."
            ),
            placementsSummary = "Paid clinical internship + highest PG INI-CET / global medical residency readiness.",
            facilities = listOf("2,500+ Bed Teaching Hospital", "Simulation Lab", "Hostels", "B.B. Dikshit Library"),
            admissionSteps = listOf(
                "Qualify NEET UG.",
                "Apply through MCC All India Quota 100% Central Institutes counselling."
            )
        )
    ) + MoreInstitutionData.institutions
}
