package com.example.data

data class Subject(
    val id: String,
    val nameEn: String,
    val nameHi: String,
    val iconName: String
)

data class Chapter(
    val id: String,
    val subjectId: String,
    val titleEn: String,
    val titleHi: String,
    val classNum: String
)

object SyllabusData {

    val classes = listOf("10", "11", "12")
    val boards = listOf("CBSE", "BSEB")
    val languages = listOf("en" to "English", "hi" to "Hindi (हिंदी)")

    fun getSubjectsFor(studentClass: String, board: String): List<Subject> {
        return if (board == "BSEB") {
            when (studentClass) {
                "10" -> listOf(
                    Subject("bseb_10_ganit", "Mathematics", "गणित (Ganit)", "math"),
                    Subject("bseb_10_vigyan", "Science", "विज्ञान (Vigyan)", "science"),
                    Subject("bseb_10_hindi", "Hindi", "हिंदी (Hindi)", "book"),
                    Subject("bseb_10_angrezi", "English", "अंग्रेज़ी (English)", "language"),
                    Subject("bseb_10_samajik", "Social Science", "सामाजिक विज्ञान (Social Science)", "history"),
                    Subject("bseb_10_sanskrit", "Sanskrit", "संस्कृत (Sanskrit)", "edit")
                )
                else -> listOf( // 11 and 12 BSEB
                    Subject("bseb_sci_physics", "Physics", "भौतिक विज्ञान (Physics)", "physics"),
                    Subject("bseb_sci_chem", "Chemistry", "रसायन विज्ञान (Chemistry)", "chemistry"),
                    Subject("bseb_sci_math", "Mathematics", "गणित (Mathematics)", "math"),
                    Subject("bseb_sci_bio", "Biology", "जीव विज्ञान (Biology)", "biology"),
                    Subject("bseb_lang_hindi", "Hindi", "हिंदी (Hindi)", "book"),
                    Subject("bseb_lang_eng", "English", "अंग्रेज़ी (English)", "language"),
                    Subject("bseb_com_accounts", "Accountancy", "लेखाशास्त्र (Accountancy)", "finance"),
                    Subject("bseb_com_bst", "Business Studies", "व्यवसाय अध्ययन (Business Studies)", "business"),
                    Subject("bseb_com_eco", "Economics", "अर्थशास्त्र (Economics)", "chart"),
                    Subject("bseb_arts_hist", "History", "इतिहास (History)", "history"),
                    Subject("bseb_arts_pol", "Political Science", "राजनीति विज्ञान (Pol Science)", "globe"),
                    Subject("bseb_arts_geo", "Geography", "भूगोल (Geography)", "map")
                )
            }
        } else { // CBSE
            when (studentClass) {
                "10" -> listOf(
                    Subject("cbse_10_math", "Mathematics", "गणित (Mathematics)", "math"),
                    Subject("cbse_10_sci", "Science", "विज्ञान (Science)", "science"),
                    Subject("cbse_10_eng", "English", "अंग्रेज़ी (English)", "language"),
                    Subject("cbse_10_hin", "Hindi", "हिंदी (Hindi)", "book"),
                    Subject("cbse_10_sst", "Social Science", "सामाजिक विज्ञान (Social Science)", "history"),
                    Subject("cbse_10_comp", "Computer Applications", "कंप्यूटर एप्लीकेशन", "computer")
                )
                else -> listOf( // 11 & 12 CBSE
                    Subject("cbse_phy", "Physics", "भौतिकी (Physics)", "physics"),
                    Subject("cbse_chem", "Chemistry", "रसायन (Chemistry)", "chemistry"),
                    Subject("cbse_math", "Mathematics", "गणित (Mathematics)", "math"),
                    Subject("cbse_bio", "Biology", "जीव विज्ञान (Biology)", "biology"),
                    Subject("cbse_eng", "English Core", "अंग्रेज़ी (English)", "language"),
                    Subject("cbse_hin", "Hindi Core", "हिंदी (Hindi)", "book"),
                    Subject("cbse_acc", "Accountancy", "लेखाशास्त्र (Accountancy)", "finance"),
                    Subject("cbse_bst", "Business Studies", "व्यावसायिक अध्ययन", "business"),
                    Subject("cbse_eco", "Economics", "अर्थशास्त्र (Economics)", "chart"),
                    Subject("cbse_cs", "Computer Science", "कंप्यूटर साइंस", "computer"),
                    Subject("cbse_ped", "Physical Education", "शारीरिक शिक्षा", "sports")
                )
            }
        }
    }

    fun getChaptersFor(subjectId: String, studentClass: String): List<Chapter> {
        return when {
            subjectId.contains("phy") -> listOf(
                Chapter("ch1", subjectId, "Units and Measurements", "मात्रक और मापन", studentClass),
                Chapter("ch2", subjectId, "Motion in a Straight Line", "सरल रेखा में गति", studentClass),
                Chapter("ch3", subjectId, "Laws of Motion", "गति के नियम", studentClass),
                Chapter("ch4", subjectId, "Work, Energy and Power", "कार्य, ऊर्जा और शक्ति", studentClass),
                Chapter("ch5", subjectId, "Rotational Motion", "घूर्णन गति", studentClass),
                Chapter("ch6", subjectId, "Gravitation", "गुरुत्वाकर्षण", studentClass),
                Chapter("ch7", subjectId, "Thermodynamics", "ऊष्मागतिकी", studentClass),
                Chapter("ch8", subjectId, "Electrostatics & Current Electricity", "वैद्युतस्थैतिकी और विद्युत धारा", studentClass),
                Chapter("ch9", subjectId, "Optics & Light", "प्रकाशिकी (Optics)", studentClass)
            )
            subjectId.contains("chem") -> listOf(
                Chapter("ch1", subjectId, "Some Basic Concepts of Chemistry", "रसायन विज्ञान की कुछ मूल अवधारणाएँ", studentClass),
                Chapter("ch2", subjectId, "Structure of Atom", "परमाणु की संरचना", studentClass),
                Chapter("ch3", subjectId, "Classification of Elements & Periodicity", "तत्वों का वर्गीकरण एवं आवर्तिता", studentClass),
                Chapter("ch4", subjectId, "Chemical Bonding & Molecular Structure", "रासायनिक आबंधन तथा आण्विक संरचना", studentClass),
                Chapter("ch5", subjectId, "Chemical Thermodynamics", "रासायनिक ऊष्मागतिकी", studentClass),
                Chapter("ch6", subjectId, "Equilibrium", "साम्यावस्था", studentClass),
                Chapter("ch7", subjectId, "Organic Chemistry - Basics", "कार्बनिक रसायन - मूलभूत सिद्धांत", studentClass),
                Chapter("ch8", subjectId, "Solutions & Electrochemistry", "विलयन एवं वैद्युतरसायन", studentClass)
            )
            subjectId.contains("math") || subjectId.contains("ganit") -> listOf(
                Chapter("ch1", subjectId, "Real Numbers / Sets & Functions", "वास्तविक संख्याएँ / समुच्चय", studentClass),
                Chapter("ch2", subjectId, "Polynomials & Quadratic Equations", "बहुपद एवं द्विघात समीकरण", studentClass),
                Chapter("ch3", subjectId, "Pair of Linear Equations", "दो चर वाले रैखिक समीकरण युग्म", studentClass),
                Chapter("ch4", subjectId, "Trigonometry & Applications", "त्रिकोणमिति और इसके अनुप्रयोग", studentClass),
                Chapter("ch5", subjectId, "Coordinate Geometry", "निर्देशांक ज्यामिति", studentClass),
                Chapter("ch6", subjectId, "Calculus (Limits, Derivatives & Integration)", "कलन (सीमा, अवकलज एवं समाकलन)", studentClass),
                Chapter("ch7", subjectId, "Probability & Statistics", "प्रायिकता एवं सांख्यिकी", studentClass)
            )
            subjectId.contains("bio") || subjectId.contains("sci") || subjectId.contains("vigyan") -> listOf(
                Chapter("ch1", subjectId, "Chemical Reactions & Equations", "रासायनिक अभिक्रियाएँ एवं समीकरण", studentClass),
                Chapter("ch2", subjectId, "Acids, Bases and Salts", "अम्ल, क्षारक एवं लवण", studentClass),
                Chapter("ch3", subjectId, "Metals and Non-metals", "धातु एवं अधातु", studentClass),
                Chapter("ch4", subjectId, "Life Processes / Cell Structure", "जैव प्रक्रम / कोशिका संरचना", studentClass),
                Chapter("ch5", subjectId, "Control and Coordination", "नियंत्रण एवं समन्वय", studentClass),
                Chapter("ch6", subjectId, "How do Organisms Reproduce?", "जीव जनन कैसे करते हैं?", studentClass),
                Chapter("ch7", subjectId, "Heredity and Evolution", "आनुवंशिकता एवं जैव विकास", studentClass),
                Chapter("ch8", subjectId, "Light - Reflection and Refraction", "प्रकाश – परावर्तन तथा अपवर्तन", studentClass),
                Chapter("ch9", subjectId, "Human Eye and Colorful World", "मानव नेत्र तथा रंगबिरंगा संसार", studentClass)
            )
            subjectId.contains("hist") || subjectId.contains("sst") || subjectId.contains("samajik") -> listOf(
                Chapter("ch1", subjectId, "Rise of Nationalism in Europe / India", "यूरोप तथा भारत में राष्ट्रवाद का उदय", studentClass),
                Chapter("ch2", subjectId, "Resources and Development", "संसाधन एवं विकास", studentClass),
                Chapter("ch3", subjectId, "Power Sharing and Federalism", "सत्ता की साझेदारी एवं संघवाद", studentClass),
                Chapter("ch4", subjectId, "Development and Sectors of Indian Economy", "विकास एवं भारतीय अर्थव्यवस्था के क्षेत्रक", studentClass),
                Chapter("ch5", subjectId, "Globalization and Democracy", "वैश्वीकरण एवं लोकतंत्र", studentClass)
            )
            subjectId.contains("eng") || subjectId.contains("angrezi") -> listOf(
                Chapter("ch1", subjectId, "Reading Comprehension & Grammar", "पठन अवबोधन एवं व्याकरण", studentClass),
                Chapter("ch2", subjectId, "A Letter to God / First Flight", "लेटर टू गॉड / फर्स्ट फ्लाइट", studentClass),
                Chapter("ch3", subjectId, "Nelson Mandela: Long Walk to Freedom", "नेल्सन मंडेला: लॉन्ग वॉक टू फ्रीडम", studentClass),
                Chapter("ch4", subjectId, "Poetry & Short Stories", "कविताएँ एवं लघु कथाएँ", studentClass)
            )
            subjectId.contains("hin") || subjectId.contains("hindi") -> listOf(
                Chapter("ch1", subjectId, "हिंदी गद्य खंड (Story Chapter 1)", "हिंदी गद्य खंड - अध्याय 1", studentClass),
                Chapter("ch2", subjectId, "हिंदी काव्य खंड (Poetry Chapter 1)", "हिंदी काव्य खंड - कविताएँ", studentClass),
                Chapter("ch3", subjectId, "हिंदी व्याकरण एवं रचना (Grammar)", "हिंदी व्याकरण (संधि, समास, कारक)", studentClass),
                Chapter("ch4", subjectId, "अपठित गद्यांश (Unseen Passages)", "अपठित गद्यांश एवं निबंध लेखन", studentClass)
            )
            else -> listOf(
                Chapter("ch1", subjectId, "Chapter 1: Fundamentals", "अध्याय 1: मूलभूत सिद्धांत", studentClass),
                Chapter("ch2", subjectId, "Chapter 2: Core Concepts", "अध्याय 2: मुख्य अवधारणाएँ", studentClass),
                Chapter("ch3", subjectId, "Chapter 3: Advanced Applications", "अध्याय 3: उन्नत अनुप्रयोग", studentClass),
                Chapter("ch4", subjectId, "Chapter 4: Practice & Review", "अध्याय 4: अभ्यास एवं पुनरावृत्ति", studentClass)
            )
        }
    }
}
