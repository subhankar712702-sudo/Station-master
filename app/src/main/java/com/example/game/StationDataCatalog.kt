package com.example.game

import com.example.model.*

object StationDataCatalog {

    val careerRanks: List<CareerRank> = listOf(
        CareerRank(1, "Trainee Station Master", 0),
        CareerRank(2, "Assistant Station Master", 200),
        CareerRank(3, "Station Master", 550),
        CareerRank(4, "Senior Station Master", 1050),
        CareerRank(5, "Station Manager", 1700)
    )

    fun rankForXp(xp: Int): CareerRank =
        careerRanks.lastOrNull { xp >= it.minXp } ?: careerRanks.first()

    val stations: List<StationSpec> = listOf(
        StationSpec(
            id = "bdgh",
            code = "BDGH",
            name = "Burdwan Ghat Halt",
            zone = "Eastern Railway (Fictional)",
            category = "Small Station",
            platforms = 2,
            trainCount = 5,
            unlockXp = 0,
            level = 1,
            description = "Two-platform heritage station overlooking the Damodar belt. Ideal for Phase 1 core operations, interlocking basics, and passenger announcements."
        ),
        StationSpec(
            id = "suri",
            code = "SURI",
            name = "Suri Suburban",
            zone = "Eastern Railway (Fictional)",
            category = "Suburban Station",
            platforms = 4,
            trainCount = 8,
            unlockXp = 220,
            level = 2,
            description = "Busy commuter station with frequent EMU locals, peak passenger assistance, and platform change announcements."
        ),
        StationSpec(
            id = "aslt",
            code = "ASLT",
            name = "Asansol Town",
            zone = "Eastern Railway (Fictional)",
            category = "Medium Station",
            platforms = 4,
            trainCount = 9,
            unlockXp = 520,
            level = 3,
            description = "Mixed passenger and coal-belt freight corridor with tighter crossings, parcel notifications, and documentation workload."
        ),
        StationSpec(
            id = "kgpw",
            code = "KGPW",
            name = "Kharagpur West Jn",
            zone = "South Eastern (Fictional)",
            category = "Railway Junction",
            platforms = 6,
            trainCount = 10,
            unlockXp = 950,
            level = 4,
            description = "Multi-direction junction demanding disciplined point routing, signal interlocking, monsoon speed cautions, and fast crew comms."
        ),
        StationSpec(
            id = "hwct",
            code = "HWCT",
            name = "Howrah Central Terminal",
            zone = "Eastern Railway (Fictional)",
            category = "Major Terminal",
            platforms = 8,
            trainCount = 12,
            unlockXp = 1500,
            level = 5,
            description = "Premier terminal with high-density express, superfast, EMU, and parcel traffic under festival rush conditions."
        )
    )

    val achievementDefs: List<AchievementDef> = listOf(
        AchievementDef("first_charge", "On Duty", "Complete your first Joining Duty & Taking Charge checklist.", 50),
        AchievementDef("zero_spad", "Safety First", "Finish a shift with Safety Score of 95 or higher.", 120),
        AchievementDef("voice_of_station", "Voice of the Station", "Broadcast 3 public announcements in a shift.", 60),
        AchievementDef("first_shift", "Full Watch Complete", "Complete and sign off an entire shift handover.", 150),
        AchievementDef("emergency_hero", "Crisis Commander", "Resolve an emergency incident following safe protocol.", 100),
        AchievementDef("polyglot", "Three Languages", "Deliver announcements in English, Bengali, and Hindi.", 80),
        AchievementDef("master_clerk", "Impeccable Records", "Log 6 or more official register entries.", 70),
        AchievementDef("academy_grad", "Certified Officer", "Complete all Training Academy modules.", 160)
    )

    fun initialJoiningDutyChecklist(): List<JoiningDutyItem> = listOf(
        JoiningDutyItem(0, "Report & Register Attendance", "Mark present in the Staff Attendance Register and record shift start time."),
        JoiningDutyItem(1, "Check Staff Duty Roster", "Verify Pointsman, Platform Porter, and RPF availability for this watch."),
        JoiningDutyItem(2, "Review Previous Shift Handover", "Read outgoing SM remarks: 'Point P102 lubricated at 05:10; PF-2 lamp checked.'"),
        JoiningDutyItem(3, "Check Pending Messages", "Inspect urgent control orders from Section Control & adjacent stations."),
        JoiningDutyItem(4, "Read Station Notices", "Review Caution Order: 45 km/h restriction over culvert km 142/3 during rain."),
        JoiningDutyItem(5, "Inspect Equipment Status", "Confirm Track Circuit, Electronic Interlocking, PA System & CCTV online."),
        JoiningDutyItem(6, "Review Station Diary", "Acknowledge previous remarks regarding passenger rush on early local."),
        JoiningDutyItem(7, "Confirm Ready for Charge", "Take formal charge of station keys, signals, and block instruments.")
    )

    fun trainsForStation(stationId: String): List<TrainState> {
        return when (stationId) {
            "bdgh" -> listOf(
                TrainState("t1", "13018", "Ganadevta Express", "Rampurhat", "Howrah", TrainType.EXPRESS, TrainDirection.DOWN, 18, 28, 1, 0, TrainStatus.APPROACHING, locoColorHex = 0xFFDC2626, coachCount = 7, positionFraction = -0.10f),
                TrainState("t2", "37812", "Burdwan Local", "Burdwan", "Howrah", TrainType.EMU_LOCAL, TrainDirection.DOWN, 60, 68, 2, 0, TrainStatus.SCHEDULED, locoColorHex = 0xFF2563EB, coachCount = 6),
                TrainState("t3", "12345", "Saraighat Link", "Howrah", "Malda", TrainType.SUPERFAST, TrainDirection.UP, 130, 142, 1, 5, TrainStatus.SCHEDULED, locoColorHex = 0xFF0EA5E9, coachCount = 8),
                TrainState("t4", "53042", "Katwa Passenger", "Katwa", "Bandel", TrainType.PASSENGER, TrainDirection.DOWN, 225, 240, 2, 0, TrainStatus.SCHEDULED, locoColorHex = 0xFF16A34A, coachCount = 6),
                TrainState("t5", "74209", "Eastern Freight Special", "Durgapur", "Dankuni", TrainType.GOODS, TrainDirection.UP, 340, 358, 1, 0, TrainStatus.SCHEDULED, locoColorHex = 0xFFCA8A04, coachCount = 9)
            )
            else -> {
                val base = listOf(
                    TrainState("s1", "13154", "Gour Express", "Balurghat", "Sealdah", TrainType.EXPRESS, TrainDirection.DOWN, 15, 26, 1, 0, TrainStatus.APPROACHING, locoColorHex = 0xFFDC2626, coachCount = 7, positionFraction = -0.10f),
                    TrainState("s2", "37314", "Suburban EMU", "Tarakeswar", "Howrah", TrainType.EMU_LOCAL, TrainDirection.DOWN, 48, 54, 2, 0, TrainStatus.SCHEDULED, locoColorHex = 0xFF2563EB, coachCount = 6),
                    TrainState("s3", "12042", "Shatabdi Link", "New Jalpaiguri", "Howrah", TrainType.SUPERFAST, TrainDirection.DOWN, 92, 102, 1, 4, TrainStatus.SCHEDULED, locoColorHex = 0xFF0EA5E9, coachCount = 8),
                    TrainState("s4", "03051", "Parcel Express", "Howrah", "Asansol", TrainType.PARCEL, TrainDirection.UP, 145, 165, 2, 0, TrainStatus.SCHEDULED, locoColorHex = 0xFFEA580C, coachCount = 6),
                    TrainState("s5", "13022", "Mithila Express", "Raxaul", "Howrah", TrainType.EXPRESS, TrainDirection.DOWN, 200, 212, 1, 8, TrainStatus.SCHEDULED, locoColorHex = 0xFF7C3AED, coachCount = 7),
                    TrainState("s6", "37825", "Evening Commuter", "Howrah", "Burdwan", TrainType.EMU_LOCAL, TrainDirection.UP, 260, 268, 2, 0, TrainStatus.SCHEDULED, locoColorHex = 0xFF2563EB, coachCount = 6),
                    TrainState("s7", "53014", "Bankura Passenger", "Bankura", "Adra", TrainType.PASSENGER, TrainDirection.UP, 320, 335, 1, 0, TrainStatus.SCHEDULED, locoColorHex = 0xFF16A34A, coachCount = 5),
                    TrainState("s8", "74188", "BCN Coal Rake", "Andal", "Haldia", TrainType.GOODS, TrainDirection.DOWN, 390, 405, 2, 0, TrainStatus.SCHEDULED, locoColorHex = 0xFFCA8A04, coachCount = 9)
                )
                base
            }
        }
    }

    fun initialPoints(): List<TrackPoint> = listOf(
        TrackPoint("P101", "Point P101 (West Entry)", PointPosition.NORMAL),
        TrackPoint("P102", "Point P102 (East Exit)", PointPosition.NORMAL)
    )

    fun initialSignals(): List<RailwaySignal> = listOf(
        RailwaySignal("S1", "Home S1 (UP)", TrainDirection.UP, null, SignalAspect.RED),
        RailwaySignal("S2", "Home S2 (DN)", TrainDirection.DOWN, null, SignalAspect.RED),
        RailwaySignal("ST1", "Starter PF-1", TrainDirection.DOWN, 1, SignalAspect.RED, isStarter = true),
        RailwaySignal("ST2", "Starter PF-2", TrainDirection.DOWN, 2, SignalAspect.RED, isStarter = true)
    )

    fun initialComms(startTime: String): List<CommMessage> = listOf(
        CommMessage(
            id = "c1",
            senderRole = "Section Control",
            senderName = "SC-2 S. Mukherjee",
            simTime = startTime,
            subject = "Shift Line Clear Notice",
            body = "Confirm you have assumed duty. Down line is clear for 13018 Ganadevta Express. Maintain PF-1 ready and confirm caution order delivery.",
            requiresAck = true,
            quickReplies = listOf(
                "Charge assumed. PF-1 ready for 13018.",
                "Received. Caution order noted in diary.",
                "Acknowledged. Will report arrival."
            )
        ),
        CommMessage(
            id = "c2",
            senderRole = "Adjacent Station",
            senderName = "SM Kalna East",
            simTime = startTime,
            subject = "Train 13018 Departed",
            body = "Train 13018 passed starter at normal speed. Estimated arrival at your outer signal in 12 minutes.",
            requiresAck = true,
            quickReplies = listOf(
                "Line Clear granted. Receiving on PF-1.",
                "Noted. Points being verified."
            )
        ),
        CommMessage(
            id = "c3",
            senderRole = "S&T Dept",
            senderName = "JE R. Das",
            simTime = startTime,
            subject = "Routine Panel Check",
            body = "Point P102 detection relay was serviced before shift change. Please report any flicker immediately.",
            requiresAck = true,
            quickReplies = listOf(
                "Noted. Indication currently steady.",
                "Will monitor P102 during first movement."
            )
        )
    )

    fun initialPassengerRequests(startTime: String): List<PassengerRequest> = listOf(
        PassengerRequest("pr1", startTime, "Senior Citizen", 1, "Wheelchair Assistance", "Elderly couple arriving by 13018 Coach S4 needs wheelchair ramp near foot overbridge.", "HIGH"),
        PassengerRequest("pr2", startTime, "Delay Enquiry", 2, "Connecting Local Enquiry", "Commuters asking about expected departure of 37812 EMU Local.", "NORMAL"),
        PassengerRequest("pr3", startTime, "Lost Property", 1, "Unattended Blue Satchel", "Passenger reported losing a blue document bag near bench #4 on Platform 1.", "HIGH")
    )

    fun initialStaff(): List<StaffMember> = listOf(
        StaffMember("st1", "B. Mondal", "Pointsman A", "06:00–14:00", true),
        StaffMember("st2", "S. Ghosh", "Pointsman B", "06:00–14:00", true),
        StaffMember("st3", "R. Hembram", "Platform Porter", "06:00–14:00", true),
        StaffMember("st4", "K. Tiwari", "RPF Constable", "06:00–14:00", true),
        StaffMember("st5", "P. Chatterjee", "Assistant SM", "06:00–14:00", true),
        StaffMember("st6", "M. Roy", "Electrician (S&T)", "06:00–14:00", false, status = "Called — En Route")
    )

    fun initialFacilities(): List<FacilityItem> = listOf(
        FacilityItem("f1", "Platform Lighting (PF 1–2)", "Electrical", true, 96, false, "All lamps energized"),
        FacilityItem("f2", "Drinking Water Taps", "Passenger", true, 92, false, "Normal pressure"),
        FacilityItem("f3", "CCTV Surveillance", "Security", true, 98, false, "8/8 cameras recording"),
        FacilityItem("f4", "PA Announcement System", "Telecom", true, 100, false, "Amplifier & mics healthy"),
        FacilityItem("f5", "LED Display Boards (PIDS)", "Telecom", false, 64, false, "PF-2 east board flickering"),
        FacilityItem("f6", "Waiting Room & Toilets", "Cleanliness", true, 85, false, "Scheduled sweep 08:30"),
        FacilityItem("f7", "Foot Overbridge Lighting", "Electrical", true, 94, false, "Healthy"),
        FacilityItem("f8", "Emergency Power Generator", "Electrical", true, 90, false, "Fuel 82%, auto-ready")
    )

    fun sampleEmergencyIncidents(): List<EmergencyIncident> = listOf(
        EmergencyIncident(
            id = "em_sig",
            code = "EM-01",
            title = "Home Signal S2 Aspect Malfunction",
            severity = "CRITICAL",
            description = "Down Home Signal S2 shows blank aspect due to suspected lamp fuse or cable fault. Approaching trains must be stopped safely.",
            simTime = "06:42",
            steps = listOf(
                EmergencyStep("es1", "Protect Running Lines", "Keep all conflicting signals at RED (Danger) immediately."),
                EmergencyStep("es2", "Inform Section Control", "Report S2 blank aspect and halt incoming down movements."),
                EmergencyStep("es3", "Dispatch S&T Technician", "Call JE S&T to inspect signal relay room and aspect lamp."),
                EmergencyStep("es4", "Log in Equipment Register", "Record fault time and reference number in registers."),
                EmergencyStep("es5", "Issue Caution Memo / Reset", "Confirm test clearance before restoring signal to normal.")
            )
        ),
        EmergencyIncident(
            id = "em_obs",
            code = "EM-02",
            title = "Track Obstruction Alert (PF-2 East)",
            severity = "CRITICAL",
            description = "Pointsman reports fallen tree branch near east turnout on Track Circuit T202 following gusty wind.",
            simTime = "07:15",
            steps = listOf(
                EmergencyStep("eo1", "Hold PF-2 Starter at RED", "Ensure no train departs or enters PF-2."),
                EmergencyStep("eo2", "Alert Train Driver & RPF", "Advise nearby crew and dispatch RPF to secure perimeter."),
                EmergencyStep("eo3", "Call Engineering Gang", "Request track clearance crew with safety flags."),
                EmergencyStep("eo4", "Broadcast PA Warning", "Warn passengers to stand away from PF-2 east end."),
                EmergencyStep("eo5", "Verify Clear Track & Log", "Obtain written clearance and enter Occurrence Register.")
            )
        ),
        EmergencyIncident(
            id = "em_med",
            code = "EM-03",
            title = "Passenger Medical Emergency",
            severity = "WARNING",
            description = "Senior passenger feels faint on Platform 1 near Coach B2. First-aid and ambulance coordination needed.",
            simTime = "08:05",
            steps = listOf(
                EmergencyStep("em1", "Dispatch Platform Staff & RPF", "Send wheelchair and first-aid kit immediately to PF-1."),
                EmergencyStep("em2", "Coordinate Medical Help", "Inform Railway Hospital / local ambulance desk."),
                EmergencyStep("em3", "Advise Train Guard", "Hold departure safely if passenger needs offloading."),
                EmergencyStep("em4", "Record Complaint/Occurrence", "Enter time and aid details into Occurrence Register.")
            )
        )
    )

    val trainingLessons: List<TrainingLesson> = listOf(
        TrainingLesson(
            id = "les_signals",
            title = "4-Aspect Colour Light Signals",
            category = "SIGNALLING",
            durationMin = 5,
            summary = "Understand Red (Stop), Yellow (Caution — pass at restricted speed, next stop), Double Yellow (Attention — next Yellow), and Green (Proceed).",
            keyPoints = listOf(
                "Red means STOP strictly before the signal post.",
                "Yellow warns the next signal ahead is at Red.",
                "Double Yellow means prepare to pass next Yellow.",
                "Safety interlocking prevents clearing conflicting signals."
            ),
            quizQuestion = "What does a Single Yellow signal aspect indicate to a locomotive pilot?",
            quizOptions = listOf(
                "Proceed at maximum speed",
                "Caution: prepare to stop at the next signal",
                "Shunting allowed only",
                "Signal under maintenance"
            ),
            correctOptionIndex = 1,
            certificateTitle = "Signal Aspect Proficiency"
        ),
        TrainingLesson(
            id = "les_interlock",
            title = "Points & Route Interlocking",
            category = "OPERATIONS",
            durationMin = 6,
            summary = "Before clearing any Home or Starter signal, track circuits must be vacant and points set + locked correctly for the intended platform.",
            keyPoints = listOf(
                "NORMAL points route straight along the Main Line (PF-1).",
                "REVERSE points divert safely onto the Loop Line (PF-2).",
                "Never toggle points while a train occupies the circuit.",
                "Always restore signals to RED immediately after passage."
            ),
            quizQuestion = "Which condition MUST be true before clearing a Home Signal to Green?",
            quizOptions = listOf(
                "Announcement already finished",
                "Target route points locked and track circuit clear",
                "Station café open",
                "Guard waved green flag early"
            ),
            correctOptionIndex = 1,
            certificateTitle = "Interlocking Safety Basics"
        ),
        TrainingLesson(
            id = "les_handover",
            title = "Duty Taking-Over & Handover",
            category = "ADMINISTRATION",
            durationMin = 4,
            summary = "Safe railway shifts depend on transparent written handover of pending trains, caution orders, faulty gear, and Station Diary remarks.",
            keyPoints = listOf(
                "Verify staff attendance before starting operations.",
                "Read and sign previous shift handover remarks.",
                "Log every failure and arrival/departure time accurately.",
                "Document open incidents before signing off your watch."
            ),
            quizQuestion = "What is the most important priority when taking over station charge?",
            quizOptions = listOf(
                "Clearing delayed trains before checking panels",
                "Checking safety notices, caution orders, and equipment status",
                "Updating ticket prices",
                "Closing the Station Diary"
            ),
            correctOptionIndex = 1,
            certificateTitle = "Duty Compliance Certificate"
        ),
        TrainingLesson(
            id = "les_emergency",
            title = "Emergency Protection Protocol",
            category = "SAFETY",
            durationMin = 5,
            summary = "In any track obstruction, signal blank, or breakdown, follow the golden rule: Protect first, inform Control second, clear only after verification.",
            keyPoints = listOf(
                "Always place conflicting signals to RED first.",
                "Never prioritize punctuality over line protection.",
                "Alert Section Control and record exact simulation time.",
                "Communicate calm, clear warnings to passengers."
            ),
            quizQuestion = "What is your very FIRST action during a sudden track obstruction alert?",
            quizOptions = listOf(
                "Speed up the next train to pass quickly",
                "Place protecting signals at RED (Danger) immediately",
                "Turn off the control room lights",
                "Wait for passengers to clear the track"
            ),
            correctOptionIndex = 1,
            certificateTitle = "Emergency Response Ready"
        )
    )
}
