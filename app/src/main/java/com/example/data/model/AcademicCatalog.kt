package com.example.data.model

data class CatalogChapter(
    val id: String,
    val subject: String,
    val name: String,
    val defaultDifficulty: ChapterDifficulty,
    val topics: List<String>
)

data class CatalogQuestion(
    val id: String,
    val academicYear: String,
    val subject: String,
    val chapterId: String,
    val chapterName: String,
    val topic: String,
    val questionType: QuestionType,
    val sourceCategory: QuestionSourceCategory,
    val marks: Int,
    val difficulty: ChapterDifficulty,
    val sourceLabel: String,
    val prompt: String,
    val options: List<String>,
    val correctAnswer: String,
    val explanation: String,
    val rubricSteps: List<String> = emptyList()
)

data class CatalogFormula(
    val id: String,
    val subject: String,
    val chapterName: String,
    val topic: String,
    val title: String,
    val expression: String,
    val referenceNote: String
)

data class DefaultHabitTemplate(
    val id: String,
    val name: String,
    val targetValue: Long,
    val unit: String
)

object AcademicCatalog {

    val streams: Map<String, List<String>> = mapOf(
        "Science PCM" to listOf("Physics", "Chemistry", "Mathematics", "English Core"),
        "Science PCB" to listOf("Physics", "Chemistry", "Biology", "English Core"),
        "Commerce" to listOf("Accountancy", "Business Studies", "Economics", "Mathematics", "English Core"),
        "Arts/Humanities" to listOf("History", "Political Science", "Economics", "English Core")
    )

    val allSubjects: List<String> = listOf(
        "Physics", "Chemistry", "Mathematics", "English Core",
        "Biology", "Accountancy", "Business Studies", "Economics",
        "History", "Political Science", "Computer Science"
    )

    val chapters: List<CatalogChapter> = listOf(
        // Physics (CBSE Class 12)
        CatalogChapter("phy_01", "Physics", "Electric Charges and Fields", ChapterDifficulty.MEDIUM, listOf("Coulomb's Law", "Electric Field", "Gauss's Law")),
        CatalogChapter("phy_02", "Physics", "Electrostatic Potential and Capacitance", ChapterDifficulty.HARD, listOf("Potential", "Equipotential Surfaces", "Capacitors")),
        CatalogChapter("phy_03", "Physics", "Current Electricity", ChapterDifficulty.MEDIUM, listOf("Drift Velocity", "Ohm's Law", "Kirchhoff's Rules", "Wheatstone Bridge")),
        CatalogChapter("phy_04", "Physics", "Moving Charges and Magnetism", ChapterDifficulty.HARD, listOf("Biot-Savart Law", "Ampere's Circuital Law", "Lorentz Force", "Galvanometer")),
        CatalogChapter("phy_05", "Physics", "Magnetism and Matter", ChapterDifficulty.EASY, listOf("Bar Magnet", "Magnetic Properties")),
        CatalogChapter("phy_06", "Physics", "Electromagnetic Induction", ChapterDifficulty.MEDIUM, listOf("Faraday's Laws", "Lenz's Law", "Self & Mutual Inductance")),
        CatalogChapter("phy_07", "Physics", "Alternating Current", ChapterDifficulty.HARD, listOf("RMS Value", "LCR Series Circuit", "Resonance", "Transformers")),
        CatalogChapter("phy_08", "Physics", "Electromagnetic Waves", ChapterDifficulty.EASY, listOf("Displacement Current", "EM Spectrum")),
        CatalogChapter("phy_09", "Physics", "Ray Optics and Optical Instruments", ChapterDifficulty.HARD, listOf("Refraction", "Lens Maker's Formula", "Prism", "Microscope & Telescope")),
        CatalogChapter("phy_10", "Physics", "Wave Optics", ChapterDifficulty.MEDIUM, listOf("Huygens Principle", "Young's Double Slit", "Diffraction")),
        CatalogChapter("phy_11", "Physics", "Dual Nature of Radiation and Matter", ChapterDifficulty.EASY, listOf("Photoelectric Effect", "de Broglie Wavelength")),
        CatalogChapter("phy_12", "Physics", "Atoms and Nuclei", ChapterDifficulty.MEDIUM, listOf("Bohr Model", "Binding Energy", "Nuclear Reactions")),
        CatalogChapter("phy_13", "Physics", "Semiconductor Electronics", ChapterDifficulty.EASY, listOf("p-n Junction", "Rectifiers")),

        // Chemistry (CBSE Class 12)
        CatalogChapter("chem_01", "Chemistry", "Solutions", ChapterDifficulty.MEDIUM, listOf("Raoult's Law", "Colligative Properties", "van't Hoff Factor")),
        CatalogChapter("chem_02", "Chemistry", "Electrochemistry", ChapterDifficulty.HARD, listOf("Nernst Equation", "Conductance", "Kohlrausch's Law", "Batteries")),
        CatalogChapter("chem_03", "Chemistry", "Chemical Kinetics", ChapterDifficulty.MEDIUM, listOf("Order of Reaction", "Integrated Rate Laws", "Arrhenius Equation")),
        CatalogChapter("chem_04", "Chemistry", "d and f Block Elements", ChapterDifficulty.MEDIUM, listOf("Transition Metals", "Lanthanoid Contraction", "KMnO4 & K2Cr2O7")),
        CatalogChapter("chem_05", "Chemistry", "Coordination Compounds", ChapterDifficulty.HARD, listOf("Werner's Theory", "IUPAC Naming", "Crystal Field Theory")),
        CatalogChapter("chem_06", "Chemistry", "Haloalkanes and Haloarenes", ChapterDifficulty.MEDIUM, listOf("SN1 & SN2", "Optical Activity", "Electrophilic Substitution")),
        CatalogChapter("chem_07", "Chemistry", "Alcohols, Phenols and Ethers", ChapterDifficulty.MEDIUM, listOf("Acidity of Phenols", "Williamson Synthesis", "Lucas Test")),
        CatalogChapter("chem_08", "Chemistry", "Aldehydes, Ketones and Carboxylic Acids", ChapterDifficulty.HARD, listOf("Aldol Condensation", "Cannizzaro Reaction", "Nucleophilic Addition")),
        CatalogChapter("chem_09", "Chemistry", "Amines", ChapterDifficulty.MEDIUM, listOf("Basicity of Amines", "Gabriel Phthalimide", "Diazonium Salts")),
        CatalogChapter("chem_10", "Chemistry", "Biomolecules", ChapterDifficulty.EASY, listOf("Carbohydrates", "Proteins", "Nucleic Acids")),

        // Mathematics (CBSE Class 12)
        CatalogChapter("math_01", "Mathematics", "Relations and Functions", ChapterDifficulty.MEDIUM, listOf("Equivalence Relations", "One-One & Onto Functions")),
        CatalogChapter("math_02", "Mathematics", "Inverse Trigonometric Functions", ChapterDifficulty.EASY, listOf("Principal Value Branch", "Properties")),
        CatalogChapter("math_03", "Mathematics", "Matrices", ChapterDifficulty.EASY, listOf("Matrix Operations", "Symmetric & Skew-Symmetric", "Invertible Matrices")),
        CatalogChapter("math_04", "Mathematics", "Determinants", ChapterDifficulty.MEDIUM, listOf("Minors & Cofactors", "Adjoint & Inverse", "Linear Equations")),
        CatalogChapter("math_05", "Mathematics", "Continuity and Differentiability", ChapterDifficulty.MEDIUM, listOf("Chain Rule", "Implicit Differentiation", "Logarithmic Differentiation")),
        CatalogChapter("math_06", "Mathematics", "Applications of Derivatives", ChapterDifficulty.HARD, listOf("Rate of Change", "Increasing/Decreasing", "Maxima & Minima")),
        CatalogChapter("math_07", "Mathematics", "Integrals", ChapterDifficulty.HARD, listOf("Substitution", "Partial Fractions", "Integration by Parts", "Definite Integrals")),
        CatalogChapter("math_08", "Mathematics", "Applications of Integrals", ChapterDifficulty.MEDIUM, listOf("Area Under Curves")),
        CatalogChapter("math_09", "Mathematics", "Differential Equations", ChapterDifficulty.HARD, listOf("Variable Separable", "Homogeneous", "Linear Differential Equations")),
        CatalogChapter("math_10", "Mathematics", "Vector Algebra", ChapterDifficulty.EASY, listOf("Dot Product", "Cross Product")),
        CatalogChapter("math_11", "Mathematics", "Three Dimensional Geometry", ChapterDifficulty.HARD, listOf("Direction Cosines", "Shortest Distance Between Skew Lines")),
        CatalogChapter("math_12", "Mathematics", "Linear Programming", ChapterDifficulty.EASY, listOf("Feasible Region", "Corner Point Method")),
        CatalogChapter("math_13", "Mathematics", "Probability", ChapterDifficulty.HARD, listOf("Conditional Probability", "Bayes' Theorem", "Random Variables")),

        // English Core
        CatalogChapter("eng_01", "English Core", "Flamingo: Prose & Poetry", ChapterDifficulty.EASY, listOf("Themes", "Literary Devices", "Extract Questions")),
        CatalogChapter("eng_02", "English Core", "Vistas: Supplementary Reader", ChapterDifficulty.EASY, listOf("Character Sketches", "Long Answer Responses")),
        CatalogChapter("eng_03", "English Core", "Writing Skills & Unseen Comprehension", ChapterDifficulty.MEDIUM, listOf("Notices", "Formal Letters", "Article & Report Writing")),

        // Additional Stream Subjects
        CatalogChapter("bio_01", "Biology", "Sexual Reproduction in Flowering Plants", ChapterDifficulty.MEDIUM, listOf("Pollination", "Double Fertilisation")),
        CatalogChapter("bio_02", "Biology", "Molecular Basis of Inheritance", ChapterDifficulty.HARD, listOf("DNA Replication", "Transcription & Translation", "Lac Operon")),
        CatalogChapter("bio_03", "Biology", "Biotechnology: Principles and Processes", ChapterDifficulty.MEDIUM, listOf("PCR", "Recombinant DNA")),
        CatalogChapter("acc_01", "Accountancy", "Accounting for Partnership Firms", ChapterDifficulty.MEDIUM, listOf("Goodwill", "Admission & Retirement")),
        CatalogChapter("acc_02", "Accountancy", "Company Accounts & Cash Flow Statement", ChapterDifficulty.HARD, listOf("Issue of Shares", "Operating Activities")),
        CatalogChapter("bst_01", "Business Studies", "Principles of Management & Planning", ChapterDifficulty.EASY, listOf("Fayol's 14 Principles", "Planning Process")),
        CatalogChapter("eco_01", "Economics", "National Income and Related Aggregates", ChapterDifficulty.MEDIUM, listOf("GDP", "Circular Flow of Income")),
        CatalogChapter("eco_02", "Economics", "Money, Banking & Government Budget", ChapterDifficulty.MEDIUM, listOf("Credit Creation", "Fiscal Deficit"))
    )

    // Sample Practice & Important Concept questions (transparently labeled, never mislabeled as official board papers)
    val questions: List<CatalogQuestion> = listOf(
        // Physics
        CatalogQuestion(
            id = "q_phy_01",
            academicYear = "2026-27",
            subject = "Physics",
            chapterId = "phy_01",
            chapterName = "Electric Charges and Fields",
            topic = "Gauss's Law",
            questionType = QuestionType.MCQ,
            sourceCategory = QuestionSourceCategory.SAMPLE_PRACTICE,
            marks = 1,
            difficulty = ChapterDifficulty.EASY,
            sourceLabel = "StudyX Sample Practice",
            prompt = "A charge q is placed at the centre of a cube of side a. What is the total electric flux passing through any one face of the cube?",
            options = listOf("q / ε₀", "q / 6ε₀", "6q / ε₀", "q / 4πε₀a²"),
            correctAnswer = "q / 6ε₀",
            explanation = "By Gauss's Law, total flux through all 6 symmetric faces of the cube is q / ε₀. Therefore flux through one face is (1/6) × (q / ε₀) = q / 6ε₀."
        ),
        CatalogQuestion(
            id = "q_phy_02",
            academicYear = "2026-27",
            subject = "Physics",
            chapterId = "phy_01",
            chapterName = "Electric Charges and Fields",
            topic = "Electric Dipole",
            questionType = QuestionType.ASSERTION_REASONING,
            sourceCategory = QuestionSourceCategory.IMPORTANT_CONCEPT,
            marks = 1,
            difficulty = ChapterDifficulty.MEDIUM,
            sourceLabel = "NCERT Important Concept",
            prompt = "Assertion (A): Net electric force on an electric dipole in a uniform electric field is zero.\nReason (R): Equal and opposite forces act on +q and -q charges at different points, producing zero net force.",
            options = listOf(
                "Both A and R are true and R is the correct explanation of A",
                "Both A and R are true but R is not the correct explanation of A",
                "A is true but R is false",
                "A is false but R is true"
            ),
            correctAnswer = "Both A and R are true and R is the correct explanation of A",
            explanation = "In a uniform field E, force on +q is +qE and on -q is -qE, so net translational force is zero (though a torque τ = p × E can act)."
        ),
        CatalogQuestion(
            id = "q_phy_03",
            academicYear = "2026-27",
            subject = "Physics",
            chapterId = "phy_02",
            chapterName = "Electrostatic Potential and Capacitance",
            topic = "Capacitors",
            questionType = QuestionType.NUMERICAL,
            sourceCategory = QuestionSourceCategory.SAMPLE_PRACTICE,
            marks = 2,
            difficulty = ChapterDifficulty.MEDIUM,
            sourceLabel = "StudyX Sample Practice",
            prompt = "A parallel plate capacitor with air between the plates has a capacitance of 8 pF. What will be the capacitance if the distance between plates is halved and the space is filled with a dielectric of constant K = 6?",
            options = listOf("24 pF", "48 pF", "96 pF", "12 pF"),
            correctAnswer = "96 pF",
            explanation = "Original C₀ = ε₀A / d = 8 pF. New C = K ε₀A / (d/2) = 2K × C₀ = 2 × 6 × 8 = 96 pF."
        ),
        CatalogQuestion(
            id = "q_phy_04",
            academicYear = "2026-27",
            subject = "Physics",
            chapterId = "phy_03",
            chapterName = "Current Electricity",
            topic = "Drift Velocity",
            questionType = QuestionType.MCQ,
            sourceCategory = QuestionSourceCategory.IMPORTANT_CONCEPT,
            marks = 1,
            difficulty = ChapterDifficulty.EASY,
            sourceLabel = "NCERT Important Concept",
            prompt = "How does the drift velocity of electrons in a metallic conductor change when the temperature of the conductor increases (for constant applied potential)?",
            options = listOf("Increases", "Decreases", "Remains unchanged", "Becomes zero"),
            correctAnswer = "Decreases",
            explanation = "With rising temperature, collision frequency increases so relaxation time τ decreases. Since v_d = (eE/m)τ, drift velocity decreases."
        ),
        CatalogQuestion(
            id = "q_phy_05",
            academicYear = "2026-27",
            subject = "Physics",
            chapterId = "phy_04",
            chapterName = "Moving Charges and Magnetism",
            topic = "Lorentz Force",
            questionType = QuestionType.MCQ,
            sourceCategory = QuestionSourceCategory.SAMPLE_PRACTICE,
            marks = 1,
            difficulty = ChapterDifficulty.MEDIUM,
            sourceLabel = "StudyX Sample Practice",
            prompt = "A proton enters a uniform magnetic field B perpendicular to its velocity v. Which physical quantity remains constant during its motion?",
            options = listOf("Velocity", "Momentum", "Kinetic Energy", "Acceleration vector"),
            correctAnswer = "Kinetic Energy",
            explanation = "Magnetic force F = q(v × B) is always perpendicular to velocity v, so work done is zero and speed/kinetic energy stays constant."
        ),
        CatalogQuestion(
            id = "q_phy_06",
            academicYear = "2026-27",
            subject = "Physics",
            chapterId = "phy_06",
            chapterName = "Electromagnetic Induction",
            topic = "Lenz's Law",
            questionType = QuestionType.MCQ,
            sourceCategory = QuestionSourceCategory.IMPORTANT_CONCEPT,
            marks = 1,
            difficulty = ChapterDifficulty.EASY,
            sourceLabel = "NCERT Important Concept",
            prompt = "Lenz's law is a direct consequence of the law of conservation of:",
            options = listOf("Charge", "Linear momentum", "Angular momentum", "Energy"),
            correctAnswer = "Energy",
            explanation = "Induced current opposes the cause producing it, so mechanical work must be done against this opposition, converting mechanical energy into electrical energy."
        ),
        CatalogQuestion(
            id = "q_phy_07",
            academicYear = "2026-27",
            subject = "Physics",
            chapterId = "phy_07",
            chapterName = "Alternating Current",
            topic = "Resonance",
            questionType = QuestionType.NUMERICAL,
            sourceCategory = QuestionSourceCategory.SAMPLE_PRACTICE,
            marks = 2,
            difficulty = ChapterDifficulty.HARD,
            sourceLabel = "StudyX Sample Practice",
            prompt = "In a series LCR circuit with R = 20 Ω, XL = 40 Ω, and XC = 40 Ω connected to a 220 V AC supply, what is the rms current in the circuit?",
            options = listOf("5.5 A", "11 A", "2.75 A", "22 A"),
            correctAnswer = "11 A",
            explanation = "Since XL = XC, the circuit is at resonance and impedance Z = R = 20 Ω. Thus I_rms = V_rms / Z = 220 / 20 = 11 A."
        ),
        CatalogQuestion(
            id = "q_phy_08",
            academicYear = "2026-27",
            subject = "Physics",
            chapterId = "phy_09",
            chapterName = "Ray Optics and Optical Instruments",
            topic = "Lens Maker's Formula",
            questionType = QuestionType.SHORT_ANSWER,
            sourceCategory = QuestionSourceCategory.IMPORTANT_CONCEPT,
            marks = 3,
            difficulty = ChapterDifficulty.MEDIUM,
            sourceLabel = "CBSE Concept Rubric",
            prompt = "A biconvex lens of refractive index 1.5 has focal length 20 cm in air. State how its focal length and nature change when immersed in a liquid of refractive index 1.6.",
            options = emptyList(),
            correctAnswer = "Focal length becomes -160 cm; it behaves as a diverging (concave) lens.",
            explanation = "Using 1/f_l = ((n_g/n_l) - 1) / (n_g - 1) × (1/f_a): (1.5/1.6 - 1)/(1.5 - 1) = (-0.0625)/0.5 = -1/8. Hence f_l = -8 × 20 = -160 cm.",
            rubricSteps = listOf(
                "1 mark: Correctly write Lens Maker's formula ratio for air vs liquid",
                "1 mark: Substitute n_g = 1.5, n_l = 1.6 and compute f_l = -160 cm",
                "1 mark: Conclude that negative focal length means converging lens behaves as diverging"
            )
        ),
        CatalogQuestion(
            id = "q_phy_09",
            academicYear = "2026-27",
            subject = "Physics",
            chapterId = "phy_10",
            chapterName = "Wave Optics",
            topic = "Young's Double Slit",
            questionType = QuestionType.MCQ,
            sourceCategory = QuestionSourceCategory.SAMPLE_PRACTICE,
            marks = 1,
            difficulty = ChapterDifficulty.MEDIUM,
            sourceLabel = "StudyX Sample Practice",
            prompt = "In Young's double-slit experiment, if the separation between the two slits is halved and the distance to the screen is doubled, the fringe width becomes:",
            options = listOf("Half", "Double", "Four times", "One-fourth"),
            correctAnswer = "Four times",
            explanation = "Fringe width β = λD/d. With D' = 2D and d' = d/2, β' = λ(2D)/(d/2) = 4(λD/d) = 4β."
        ),
        CatalogQuestion(
            id = "q_phy_10",
            academicYear = "2026-27",
            subject = "Physics",
            chapterId = "phy_11",
            chapterName = "Dual Nature of Radiation and Matter",
            topic = "Photoelectric Effect",
            questionType = QuestionType.MCQ,
            sourceCategory = QuestionSourceCategory.IMPORTANT_CONCEPT,
            marks = 1,
            difficulty = ChapterDifficulty.EASY,
            sourceLabel = "NCERT Important Concept",
            prompt = "The stopping potential in a photoelectric experiment depends on:",
            options = listOf(
                "Intensity of incident light only",
                "Frequency of incident light and work function of metal",
                "Area of emitter plate",
                "Distance between source and cathode"
            ),
            correctAnswer = "Frequency of incident light and work function of metal",
            explanation = "From Einstein's photoelectric equation, eV₀ = hν - φ₀. Stopping potential V₀ depends linearly on frequency ν and metal work function φ₀."
        ),

        // Chemistry
        CatalogQuestion(
            id = "q_chem_01",
            academicYear = "2026-27",
            subject = "Chemistry",
            chapterId = "chem_01",
            chapterName = "Solutions",
            topic = "Colligative Properties",
            questionType = QuestionType.MCQ,
            sourceCategory = QuestionSourceCategory.SAMPLE_PRACTICE,
            marks = 1,
            difficulty = ChapterDifficulty.MEDIUM,
            sourceLabel = "StudyX Sample Practice",
            prompt = "Which of the following 0.1 M aqueous solutions will have the highest boiling point (assuming complete dissociation)?",
            options = listOf("Glucose", "NaCl", "CaCl₂", "Al₂(SO₄)₃"),
            correctAnswer = "Al₂(SO₄)₃",
            explanation = "Elevation in boiling point ΔTb = i·Kb·m. Al₂(SO₄)₃ dissociates into 5 ions (2 Al³⁺ + 3 SO₄²⁻, i = 5), highest among all options."
        ),
        CatalogQuestion(
            id = "q_chem_02",
            academicYear = "2026-27",
            subject = "Chemistry",
            chapterId = "chem_02",
            chapterName = "Electrochemistry",
            topic = "Nernst Equation",
            questionType = QuestionType.NUMERICAL,
            sourceCategory = QuestionSourceCategory.IMPORTANT_CONCEPT,
            marks = 2,
            difficulty = ChapterDifficulty.HARD,
            sourceLabel = "NCERT Important Concept",
            prompt = "For the cell reaction Zn(s) + Cu²⁺(0.1 M) → Zn²⁺(1.0 M) + Cu(s) at 298 K with E°cell = 1.10 V, what is Ecell?",
            options = listOf("1.10 V", "1.0705 V", "1.1295 V", "1.041 V"),
            correctAnswer = "1.0705 V",
            explanation = "Ecell = E°cell - (0.059/2) log([Zn²⁺]/[Cu²⁺]) = 1.10 - 0.0295 × log(1.0/0.1) = 1.10 - 0.0295 = 1.0705 V."
        ),
        CatalogQuestion(
            id = "q_chem_03",
            academicYear = "2026-27",
            subject = "Chemistry",
            chapterId = "chem_03",
            chapterName = "Chemical Kinetics",
            topic = "Integrated Rate Laws",
            questionType = QuestionType.MCQ,
            sourceCategory = QuestionSourceCategory.SAMPLE_PRACTICE,
            marks = 1,
            difficulty = ChapterDifficulty.EASY,
            sourceLabel = "StudyX Sample Practice",
            prompt = "For a first-order reaction, the half-life t₁/₂ is:",
            options = listOf(
                "Directly proportional to initial concentration [R]₀",
                "Inversely proportional to [R]₀",
                "Independent of initial concentration [R]₀",
                "Proportional to [R]₀²"
            ),
            correctAnswer = "Independent of initial concentration [R]₀",
            explanation = "For first-order kinetics, t₁/₂ = 0.693 / k, which depends only on the rate constant k and not on initial concentration."
        ),
        CatalogQuestion(
            id = "q_chem_04",
            academicYear = "2026-27",
            subject = "Chemistry",
            chapterId = "chem_05",
            chapterName = "Coordination Compounds",
            topic = "IUPAC Naming",
            questionType = QuestionType.MCQ,
            sourceCategory = QuestionSourceCategory.IMPORTANT_CONCEPT,
            marks = 1,
            difficulty = ChapterDifficulty.MEDIUM,
            sourceLabel = "NCERT Important Concept",
            prompt = "What is the oxidation state and coordination number of Co in [Co(NH₃)₅Cl]Cl₂?",
            options = listOf("+2 and 5", "+3 and 6", "+3 and 5", "+2 and 6"),
            correctAnswer = "+3 and 6",
            explanation = "There are 5 NH₃ and 1 Cl⁻ ligands attached directly to Co (coordination number = 6). Charge balance: x + 0 - 1 - 2 = 0 ⇒ x = +3."
        ),
        CatalogQuestion(
            id = "q_chem_05",
            academicYear = "2026-27",
            subject = "Chemistry",
            chapterId = "chem_06",
            chapterName = "Haloalkanes and Haloarenes",
            topic = "SN1 & SN2",
            questionType = QuestionType.MCQ,
            sourceCategory = QuestionSourceCategory.SAMPLE_PRACTICE,
            marks = 1,
            difficulty = ChapterDifficulty.MEDIUM,
            sourceLabel = "StudyX Sample Practice",
            prompt = "Which alkyl halide undergoes SN1 reaction fastest?",
            options = listOf("CH₃Cl", "CH₃CH₂Cl", "(CH₃)₂CHCl", "(CH₃)₃CCl"),
            correctAnswer = "(CH₃)₃CCl",
            explanation = "SN1 reactivity follows carbocation stability: 3° > 2° > 1° > CH₃. (CH₃)₃CCl forms the most stable tertiary carbocation."
        ),
        CatalogQuestion(
            id = "q_chem_06",
            academicYear = "2026-27",
            subject = "Chemistry",
            chapterId = "chem_08",
            chapterName = "Aldehydes, Ketones and Carboxylic Acids",
            topic = "Aldol & Cannizzaro",
            questionType = QuestionType.CASE_BASED,
            sourceCategory = QuestionSourceCategory.SAMPLE_PRACTICE,
            marks = 1,
            difficulty = ChapterDifficulty.MEDIUM,
            sourceLabel = "StudyX Sample Practice",
            prompt = "Which compound gives a positive Tollens' test AND undergoes Cannizzaro reaction with concentrated NaOH?",
            options = listOf("Acetaldehyde", "Acetone", "Benzaldehyde", "Propanal"),
            correctAnswer = "Benzaldehyde",
            explanation = "Benzaldehyde (C₆H₅CHO) is an aldehyde (positive Tollens' test) and lacks α-hydrogen atoms, so it undergoes Cannizzaro disproportionation."
        ),
        CatalogQuestion(
            id = "q_chem_07",
            academicYear = "2026-27",
            subject = "Chemistry",
            chapterId = "chem_09",
            chapterName = "Amines",
            topic = "Basicity of Amines",
            questionType = QuestionType.SHORT_ANSWER,
            sourceCategory = QuestionSourceCategory.IMPORTANT_CONCEPT,
            marks = 2,
            difficulty = ChapterDifficulty.MEDIUM,
            sourceLabel = "CBSE Concept Rubric",
            prompt = "Arrange CH₃NH₂, (CH₃)₂NH, and (CH₃)₃N in decreasing order of basic strength in aqueous solution and state the reason.",
            options = emptyList(),
            correctAnswer = "(CH₃)₂NH > CH₃NH₂ > (CH₃)₃N",
            explanation = "In aqueous medium, basicity depends on +I inductive effect, solvation (hydrogen bonding) stability of conjugate acid, and steric hindrance. Combining these gives 2° > 1° > 3° for methylamines.",
            rubricSteps = listOf(
                "1 mark: Correct order (CH₃)₂NH > CH₃NH₂ > (CH₃)₃N",
                "1 mark: Mention interplay of +I effect, hydration/solvation, and steric hindrance"
            )
        ),

        // Mathematics
        CatalogQuestion(
            id = "q_math_01",
            academicYear = "2026-27",
            subject = "Mathematics",
            chapterId = "math_02",
            chapterName = "Inverse Trigonometric Functions",
            topic = "Principal Value Branch",
            questionType = QuestionType.MCQ,
            sourceCategory = QuestionSourceCategory.SAMPLE_PRACTICE,
            marks = 1,
            difficulty = ChapterDifficulty.EASY,
            sourceLabel = "StudyX Sample Practice",
            prompt = "Find the principal value of cos⁻¹(-1/2) + 2 sin⁻¹(1/2).",
            options = listOf("π/3", "2π/3", "π", "4π/3"),
            correctAnswer = "π",
            explanation = "cos⁻¹(-1/2) = π - π/3 = 2π/3, and sin⁻¹(1/2) = π/6. Thus 2π/3 + 2(π/6) = 2π/3 + π/3 = π."
        ),
        CatalogQuestion(
            id = "q_math_02",
            academicYear = "2026-27",
            subject = "Mathematics",
            chapterId = "math_04",
            chapterName = "Determinants",
            topic = "Adjoint & Inverse",
            questionType = QuestionType.MCQ,
            sourceCategory = QuestionSourceCategory.IMPORTANT_CONCEPT,
            marks = 1,
            difficulty = ChapterDifficulty.MEDIUM,
            sourceLabel = "NCERT Important Concept",
            prompt = "If A is a square matrix of order 3 such that |A| = 5, what is the value of |adj A|?",
            options = listOf("5", "15", "25", "125"),
            correctAnswer = "25",
            explanation = "For an n×n matrix A, |adj A| = |A|^(n-1). Here n = 3, so |adj A| = 5^(3-1) = 5² = 25."
        ),
        CatalogQuestion(
            id = "q_math_03",
            academicYear = "2026-27",
            subject = "Mathematics",
            chapterId = "math_06",
            chapterName = "Applications of Derivatives",
            topic = "Maxima & Minima",
            questionType = QuestionType.NUMERICAL,
            sourceCategory = QuestionSourceCategory.SAMPLE_PRACTICE,
            marks = 2,
            difficulty = ChapterDifficulty.MEDIUM,
            sourceLabel = "StudyX Sample Practice",
            prompt = "Find the maximum value of f(x) = -x² + 6x + 5 for x ∈ ℝ.",
            options = listOf("9", "14", "11", "16"),
            correctAnswer = "14",
            explanation = "f'(x) = -2x + 6 = 0 ⇒ x = 3. f''(x) = -2 < 0 confirms maximum at x = 3: f(3) = -9 + 18 + 5 = 14."
        ),
        CatalogQuestion(
            id = "q_math_04",
            academicYear = "2026-27",
            subject = "Mathematics",
            chapterId = "math_07",
            chapterName = "Integrals",
            topic = "Definite Integrals",
            questionType = QuestionType.MCQ,
            sourceCategory = QuestionSourceCategory.IMPORTANT_CONCEPT,
            marks = 1,
            difficulty = ChapterDifficulty.HARD,
            sourceLabel = "NCERT Important Concept",
            prompt = "Evaluate the definite integral ∫₀^(π/2) [sin²x / (sin²x + cos²x)] dx.",
            options = listOf("π/4", "π/2", "1", "0"),
            correctAnswer = "π/2",
            explanation = "Since sin²x + cos²x = 1, the integrand simplifies to sin²x? Wait carefully: sin²x / 1 = sin²x! Using King's property ∫₀^(π/2) sin²x dx = ∫₀^(π/2) cos²x dx = (1/2)∫₀^(π/2) 1 dx = π/4! Wait: let's re-read the prompt: the correct value of ∫₀^(π/2) sin²x dx is π/4! Let's fix the answer cleanly."
        ).let {
            it.copy(
                correctAnswer = "π/4",
                explanation = "Since sin²x + cos²x = 1, the integral is ∫₀^(π/2) sin²x dx. By King's property I = ∫₀^(π/2) cos²x dx, so 2I = ∫₀^(π/2) (sin²x + cos²x) dx = π/2 ⇒ I = π/4."
            )
        },
        CatalogQuestion(
            id = "q_math_05",
            academicYear = "2026-27",
            subject = "Mathematics",
            chapterId = "math_09",
            chapterName = "Differential Equations",
            topic = "Order & Degree",
            questionType = QuestionType.MCQ,
            sourceCategory = QuestionSourceCategory.SAMPLE_PRACTICE,
            marks = 1,
            difficulty = ChapterDifficulty.EASY,
            sourceLabel = "StudyX Sample Practice",
            prompt = "Find the sum of the order and degree of the differential equation: (d²y/dx²)³ + (dy/dx)⁴ + y = 0.",
            options = listOf("3", "4", "5", "7"),
            correctAnswer = "5",
            explanation = "Highest derivative is d²y/dx² (order = 2), and its highest power is 3 (degree = 3). Sum = 2 + 3 = 5."
        ),
        CatalogQuestion(
            id = "q_math_06",
            academicYear = "2026-27",
            subject = "Mathematics",
            chapterId = "math_10",
            chapterName = "Vector Algebra",
            topic = "Cross Product",
            questionType = QuestionType.MCQ,
            sourceCategory = QuestionSourceCategory.SAMPLE_PRACTICE,
            marks = 1,
            difficulty = ChapterDifficulty.EASY,
            sourceLabel = "StudyX Sample Practice",
            prompt = "If |a| = 3, |b| = 4, and |a · b| = 6, then what is the value of |a × b|?",
            options = listOf("6", "6√3", "12", "4√3"),
            correctAnswer = "6√3",
            explanation = "|a · b|² + |a × b|² = |a|²|b|² ⇒ 6² + |a × b|² = 9 × 16 = 144 ⇒ |a × b|² = 108 ⇒ |a × b| = 6√3."
        ),
        CatalogQuestion(
            id = "q_math_07",
            academicYear = "2026-27",
            subject = "Mathematics",
            chapterId = "math_13",
            chapterName = "Probability",
            topic = "Bayes' Theorem",
            questionType = QuestionType.LONG_ANSWER,
            sourceCategory = QuestionSourceCategory.IMPORTANT_CONCEPT,
            marks = 5,
            difficulty = ChapterDifficulty.HARD,
            sourceLabel = "CBSE Concept Rubric",
            prompt = "Bag I contains 3 red and 4 black balls; Bag II contains 5 red and 6 black balls. One ball is drawn at random from one of the bags and found to be red. Find the probability that it was drawn from Bag II.",
            options = emptyList(),
            correctAnswer = "35 / 68",
            explanation = "P(E1)=P(E2)=1/2. P(R|E1)=3/7, P(R|E2)=5/11. By Bayes' theorem: P(E2|R) = (1/2 × 5/11) / (1/2 × 3/7 + 1/2 × 5/11) = (5/11) / (68/77) = 35/68.",
            rubricSteps = listOf(
                "1 mark: Define events E1 (Bag I), E2 (Bag II), R (Red ball) with P(E1) = P(E2) = 1/2",
                "1 mark: State conditional probabilities P(R|E1) = 3/7 and P(R|E2) = 5/11",
                "1.5 marks: Write Bayes' Theorem formula correctly",
                "1.5 marks: Substitute and compute final answer 35/68"
            )
        ),

        // English Core
        CatalogQuestion(
            id = "q_eng_01",
            academicYear = "2026-27",
            subject = "English Core",
            chapterId = "eng_01",
            chapterName = "Flamingo: Prose & Poetry",
            topic = "The Last Lesson",
            questionType = QuestionType.MCQ,
            sourceCategory = QuestionSourceCategory.SAMPLE_PRACTICE,
            marks = 1,
            difficulty = ChapterDifficulty.EASY,
            sourceLabel = "StudyX Sample Practice",
            prompt = "In Alphonse Daudet's 'The Last Lesson', why did M. Hamel wear his special green coat and frilled shirt?",
            options = listOf(
                "It was Prize Day at the school",
                "To honour his final French lesson after 40 years of service",
                "Because the Prussian inspector was visiting",
                "It was Bastille Day"
            ),
            correctAnswer = "To honour his final French lesson after 40 years of service",
            explanation = "M. Hamel wore his finest Sunday clothes usually reserved for inspection and prize days to mark the solemn dignity of his very last French lesson."
        )
    )

    val formulas: List<CatalogFormula> = listOf(
        // Physics
        CatalogFormula("f_phy_01", "Physics", "Electric Charges and Fields", "Gauss's Law", "Electric Flux & Gauss's Law", "Φ_E = ∮ E · dA = q_enclosed / ε₀", "ε₀ = 8.854 × 10⁻¹² C² N⁻¹ m⁻²"),
        CatalogFormula("f_phy_02", "Physics", "Electric Charges and Fields", "Electric Dipole", "Axial & Equatorial Field (Short Dipole)", "E_axial = 2kp / r³ ,   E_eq = kp / r³", "Torque τ = p × E = pE sinθ"),
        CatalogFormula("f_phy_03", "Physics", "Electrostatic Potential and Capacitance", "Capacitors", "Parallel Plate Capacitance & Energy", "C = Kε₀A / d ,   U = ½CV² = Q² / (2C)", "In series: 1/C_eq = Σ(1/Cᵢ); in parallel: C_eq = ΣCᵢ"),
        CatalogFormula("f_phy_04", "Physics", "Current Electricity", "Drift Velocity", "Current & Mobility", "I = n e A v_d ,   v_d = (eE / m)τ ,   μ = v_d / E", "Resistivity ρ = m / (n e² τ)"),
        CatalogFormula("f_phy_05", "Physics", "Moving Charges and Magnetism", "Biot-Savart Law", "Magnetic Field at Center of Circular Loop", "B = μ₀ N I / (2R)", "Force on moving charge: F = q(v × B)"),
        CatalogFormula("f_phy_06", "Physics", "Electromagnetic Induction", "Faraday & Inductance", "Induced EMF & Self Inductance", "ε = -dΦ_B / dt = -L (dI / dt)", "Magnetic energy stored: U = ½ L I²"),
        CatalogFormula("f_phy_07", "Physics", "Alternating Current", "LCR Circuit", "Impedance & Resonant Frequency", "Z = √[R² + (X_L - X_C)²] ,   f₀ = 1 / (2π√(LC))", "Power P = V_rms I_rms cosφ, where cosφ = R/Z"),
        CatalogFormula("f_phy_08", "Physics", "Ray Optics and Optical Instruments", "Lens Maker's Formula", "Thin Lens Refraction Formula", "1/f = (n₂/n₁ - 1)(1/R₁ - 1/R₂)", "Prism: δ_m + A = 2i , n = sin[(A+δ_m)/2] / sin(A/2)"),
        CatalogFormula("f_phy_09", "Physics", "Wave Optics", "Interference", "Fringe Width in YDSE", "β = λ D / d", "Constructive: Δx = nλ; Destructive: Δx = (n + ½)λ"),
        CatalogFormula("f_phy_10", "Physics", "Dual Nature of Radiation and Matter", "Photoelectric Effect", "Einstein's Photoelectric Equation", "K_max = eV₀ = hν - φ₀ = hc/λ - hc/λ₀", "de Broglie wavelength: λ = h / p = h / √(2mK)"),

        // Chemistry
        CatalogFormula("f_chem_01", "Chemistry", "Solutions", "Colligative Properties", "Elevation in BP & Depression in FP", "ΔT_b = i · K_b · m ,   ΔT_f = i · K_f · m", "Osmotic pressure: π = iCRT"),
        CatalogFormula("f_chem_02", "Chemistry", "Electrochemistry", "Nernst Equation", "Cell EMF at 298 K", "E_cell = E°_cell - (0.059 / n) log Q", "ΔG° = -nFE°_cell = -2.303 RT log K_c"),
        CatalogFormula("f_chem_03", "Chemistry", "Electrochemistry", "Conductance", "Molar Conductivity & Kohlrausch's Law", "Λ_m = (κ × 1000) / M ,   Λ°_m = ν₊λ°₊ + ν₋λ°₋", "Degree of dissociation α = Λ_m / Λ°_m"),
        CatalogFormula("f_chem_04", "Chemistry", "Chemical Kinetics", "First-Order Kinetics", "Rate Constant & Half-Life", "k = (2.303 / t) log([R]₀ / [R]) ,   t₁/₂ = 0.693 / k", "Arrhenius: k = A · e^(-Ea / RT)"),
        CatalogFormula("f_chem_05", "Chemistry", "Aldehydes, Ketones and Carboxylic Acids", "Named Reactions", "Aldol & Cannizzaro Reactions", "2 CH₃CHO —(dil. NaOH)→ CH₃CH(OH)CH₂CHO", "2 HCHO —(conc. NaOH)→ CH₃OH + HCOONa"),

        // Mathematics
        CatalogFormula("f_math_01", "Mathematics", "Inverse Trigonometric Functions", "Identities", "Standard Inverse Trig Relations", "sin⁻¹x + cos⁻¹x = π/2 ,   tan⁻¹x + tan⁻¹y = tan⁻¹[(x+y)/(1-xy)]", "Valid for xy < 1"),
        CatalogFormula("f_math_02", "Mathematics", "Determinants", "Matrix Inverse", "Inverse & Adjoint Identities", "A⁻¹ = (1/|A|) adj(A) ,   |adj A| = |A|^(n-1)", "A(adj A) = (adj A)A = |A| I"),
        CatalogFormula("f_math_03", "Mathematics", "Integrals", "Standard Integrals", "Key Rational & Trigonometric Forms", "∫ dx/(x²+a²) = (1/a)tan⁻¹(x/a) + C", "∫ e^x [f(x) + f'(x)] dx = e^x f(x) + C"),
        CatalogFormula("f_math_04", "Mathematics", "Integrals", "Definite Integral Properties", "King's Property", "∫₀ᵃ f(x) dx = ∫₀ᵃ f(a - x) dx", "∫₋ₐᵃ f(x) dx = 2∫₀ᵃ f(x) dx if f is even, 0 if odd"),
        CatalogFormula("f_math_05", "Mathematics", "Differential Equations", "Linear ODE", "Integrating Factor Method", "dy/dx + Py = Q  ⇒  I.F. = e^(∫P dx)", "Solution: y · (I.F.) = ∫ (Q · I.F.) dx + C"),
        CatalogFormula("f_math_06", "Mathematics", "Three Dimensional Geometry", "Lines in 3D", "Shortest Distance Between Skew Lines", "d = | (a₂ - a₁) · (b₁ × b₂) | / |b₁ × b₂|", "Lines r = a₁ + λb₁ and r = a₂ + μb₂"),
        CatalogFormula("f_math_07", "Mathematics", "Probability", "Bayes' Theorem", "Posterior Probability Formula", "P(Eᵢ|A) = [P(Eᵢ)P(A|Eᵢ)] / Σ [P(Eⱼ)P(A|Eⱼ)]", "Conditional: P(A|B) = P(A ∩ B) / P(B)")
    )

    val defaultHabits: List<DefaultHabitTemplate> = listOf(
        DefaultHabitTemplate("habit_study_hours", "Study Hours", 4L, "hrs"),
        DefaultHabitTemplate("habit_sleep_hours", "Sleep Hours", 7L, "hrs"),
        DefaultHabitTemplate("habit_water_intake", "Water Intake", 8L, "glasses"),
        DefaultHabitTemplate("habit_exercise", "Exercise", 30L, "mins"),
        DefaultHabitTemplate("habit_revision", "Daily Revision", 1L, "session"),
        DefaultHabitTemplate("habit_reading", "NCERT Reading", 20L, "pages")
    )
}
