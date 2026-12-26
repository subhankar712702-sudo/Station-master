package com.example.localization

data class AppStrings(
    val appTitle: String,
    val appSubtitle: String,
    val startNewCareer: String,
    val continueGame: String,
    val trainingAcademy: String,
    val freePlay: String,
    val emergencyTraining: String,
    val stationSelection: String,
    val careerProfile: String,
    val achievements: String,
    val settings: String,
    val about: String,
    val navDashboard: String,
    val navTrains: String,
    val navTrackSignals: String,
    val navComms: String,
    val navAnnounce: String,
    val navPassengers: String,
    val navRegisters: String,
    val navStaffFacilities: String,
    val navEmergencies: String,
    val navHandover: String,
    val mainMenu: String,
    val joiningDutyTitle: String,
    val beginOperations: String,
    val shiftHandover: String,
    val safetyPriorityNotice: String,
    val offlineBadge: String,
    val paused: String,
    val activeAlert: String,
    val broadcastAnnouncement: String,
    val acknowledge: String,
    val answerCall: String,
    val recordArrival: String,
    val recordDeparture: String,
    val clearSignal: String,
    val backToRed: String,
    val safetyRating: String,
    val dutyScore: String,
    val back: String
)

object LocalizedStrings {
    private val en = AppStrings(
        appTitle = "INDIAN RAILWAY",
        appSubtitle = "STATION MASTER SIMULATOR",
        startNewCareer = "Start New Career",
        continueGame = "Continue Game",
        trainingAcademy = "Training Academy",
        freePlay = "Free Play",
        emergencyTraining = "Emergency Training",
        stationSelection = "Station Selection",
        careerProfile = "Career Profile",
        achievements = "Achievements",
        settings = "Settings",
        about = "About",
        navDashboard = "Control Room",
        navTrains = "Trains",
        navTrackSignals = "Track & Signals",
        navComms = "Comms",
        navAnnounce = "Announce",
        navPassengers = "Passengers",
        navRegisters = "Registers",
        navStaffFacilities = "Staff & Gear",
        navEmergencies = "Emergency",
        navHandover = "Handover",
        mainMenu = "Menu",
        joiningDutyTitle = "Taking Charge — Joining Duty",
        beginOperations = "Begin Station Operations",
        shiftHandover = "Complete Shift Handover",
        safetyPriorityNotice = "Safety always comes before punctuality.",
        offlineBadge = "OFFLINE SIMULATION",
        paused = "PAUSED",
        activeAlert = "ACTIVE ALERT",
        broadcastAnnouncement = "Broadcast Announcement",
        acknowledge = "Acknowledge",
        answerCall = "Answer Call",
        recordArrival = "Log Arrival",
        recordDeparture = "Log Departure",
        clearSignal = "Clear Signal",
        backToRed = "Set Danger (Red)",
        safetyRating = "Safety",
        dutyScore = "Score",
        back = "Back"
    )

    private val bn = AppStrings(
        appTitle = "ভারতীয় রেলওয়ে",
        appSubtitle = "স্টেশন মাস্টার সিমুলেটর",
        startNewCareer = "নতুন ক্যারিয়ার শুরু",
        continueGame = "খেলা চালিয়ে যান",
        trainingAcademy = "প্রশিক্ষণ একাডেমি",
        freePlay = "ফ্রি প্লে",
        emergencyTraining = "জরুরি প্রশিক্ষণ",
        stationSelection = "স্টেশন নির্বাচন",
        careerProfile = "ক্যারিয়ার প্রোফাইল",
        achievements = "অর্জনসমূহ",
        settings = "সেটিংস",
        about = "সম্পর্কে",
        navDashboard = "কন্ট্রোল রুম",
        navTrains = "ট্রেন তালিকা",
        navTrackSignals = "ট্র্যাক ও সিগন্যাল",
        navComms = "যোগাযোগ",
        navAnnounce = "ঘোষণা",
        navPassengers = "যাত্রী সেবা",
        navRegisters = "রেজিস্টার",
        navStaffFacilities = "কর্মী ও ব্যবস্থা",
        navEmergencies = "জরুরি কেন্দ্র",
        navHandover = "দায়িত্ব হস্তান্তর",
        mainMenu = "মেনু",
        joiningDutyTitle = "দায়িত্ব গ্রহণ — ডিউটিতে যোগদান",
        beginOperations = "স্টেশন পরিচালনা শুরু করুন",
        shiftHandover = "শিফট হস্তান্তর সম্পন্ন করুন",
        safetyPriorityNotice = "সময়ানুবর্তিতার চেয়ে নিরাপত্তা সর্বদা অগ্রাধিকার পায়।",
        offlineBadge = "অফলাইন সিমুলেশন",
        paused = "বিরতি",
        activeAlert = "সক্রিয় সতর্কতা",
        broadcastAnnouncement = "ঘোষণা প্রচার করুন",
        acknowledge = "স্বীকার করুন",
        answerCall = "কল ধরুন",
        recordArrival = "আগমন নথিভুক্ত",
        recordDeparture = "প্রস্থান নথিভুক্ত",
        clearSignal = "সিগন্যাল ক্লিয়ার",
        backToRed = "লাল (বিপদ) করুন",
        safetyRating = "নিরাপত্তা",
        dutyScore = "স্কোর",
        back = "ফিরে যান"
    )

    private val hi = AppStrings(
        appTitle = "भारतीय रेल",
        appSubtitle = "स्टेशन मास्टर सिम्युलेटर",
        startNewCareer = "नया करियर शुरू करें",
        continueGame = "खेल जारी रखें",
        trainingAcademy = "प्रशिक्षण अकादमी",
        freePlay = "फ़्री प्ले",
        emergencyTraining = "आपातकालीन प्रशिक्षण",
        stationSelection = "स्टेशन चयन",
        careerProfile = "करियर प्रोफ़ाइल",
        achievements = "उपलब्धियाँ",
        settings = "सेटिंग्स",
        about = "परिचय",
        navDashboard = "कंट्रोल रूम",
        navTrains = "ट्रेनें",
        navTrackSignals = "ट्रैक व सिग्नल",
        navComms = "संचार",
        navAnnounce = "उद्घोषणा",
        navPassengers = "यात्री सेवा",
        navRegisters = "रजिस्टर",
        navStaffFacilities = "कर्मचारी व सुविधा",
        navEmergencies = "आपात केंद्र",
        navHandover = "कार्यभार सौंपें",
        mainMenu = "मेनू",
        joiningDutyTitle = "कार्यभार ग्रहण — ड्यूटी जॉइनिंग",
        beginOperations = "स्टेशन संचालन शुरू करें",
        shiftHandover = "शिफ्ट हैंडओवर पूरा करें",
        safetyPriorityNotice = "सुरक्षा हमेशा समयपालन से ऊपर होती है।",
        offlineBadge = "ऑफ़लाइन सिम्युलेशन",
        paused = "रुका हुआ",
        activeAlert = "सक्रिय चेतावनी",
        broadcastAnnouncement = "उद्घोषणा प्रसारित करें",
        acknowledge = "स्वीकार करें",
        answerCall = "कॉल उठाएँ",
        recordArrival = "आगमन दर्ज करें",
        recordDeparture = "प्रस्थान दर्ज करें",
        clearSignal = "सिग्नल क्लियर",
        backToRed = "लाल (खतरा) करें",
        safetyRating = "सुरक्षा",
        dutyScore = "स्कोर",
        back = "वापस"
    )

    fun forLanguage(language: AppLanguage): AppStrings = when (language) {
        AppLanguage.ENGLISH -> en
        AppLanguage.BENGALI -> bn
        AppLanguage.HINDI -> hi
    }

    fun buildAnnouncementText(
        language: AppLanguage,
        type: String,
        trainNumber: String,
        trainName: String,
        platform: Int,
        delayMinutes: Int,
        stationName: String
    ): String {
        val spacedNo = trainNumber.toCharArray().joinToString(" ")
        return when (language) {
            AppLanguage.ENGLISH -> when (type) {
                "ARRIVAL" -> "May I have your attention please. Train number $spacedNo, $trainName, is arriving shortly on platform number $platform."
                "DEPARTURE" -> "Attention please. Train number $spacedNo, $trainName, standing on platform number $platform is ready to depart. Passengers are requested to board safely."
                "PLATFORM_CHANGE" -> "Kind attention please. Train number $spacedNo, $trainName, will now arrive on platform number $platform instead of its scheduled platform. Inconvenience is regretted."
                "DELAY" -> "Attention passengers. Train number $spacedNo, $trainName, is running late by approximately $delayMinutes minutes. We regret the inconvenience."
                "EMERGENCY" -> "Emergency attention at $stationName. Passengers are requested to remain calm, move away from the platform edge, and follow instructions from Railway Staff and RPF."
                else -> "Welcome to $stationName. Please keep your luggage safe, stand behind the yellow line, and contact the Station Master office for senior citizen or special assistance."
            }
            AppLanguage.BENGALI -> when (type) {
                "ARRIVAL" -> "অনুগ্রহ করে শুনুন। ট্রেন নম্বর $spacedNo, $trainName, কিছুক্ষণের মধ্যেই $platform নম্বর প্ল্যাটফর্মে প্রবেশ করছে।"
                "DEPARTURE" -> "যাত্রীদের দৃষ্টি আকর্ষণ করছি। $platform নম্বর প্ল্যাটফর্মে দাঁড়ানো ট্রেন নম্বর $spacedNo, $trainName, ছাড়ার জন্য প্রস্তুত।"
                "PLATFORM_CHANGE" -> "বিশেষ ঘোষণা। ট্রেন নম্বর $spacedNo, $trainName, নির্ধারিত প্ল্যাটফর্মের পরিবর্তে $platform নম্বর প্ল্যাটফর্মে আসবে।"
                "DELAY" -> "অনুগ্রহ করে শুনুন। ট্রেন নম্বর $spacedNo, $trainName, প্রায় $delayMinutes মিনিট বিলম্বে চলছে। অসুবিধার জন্য আমরা দুঃখিত।"
                "EMERGENCY" -> "$stationName স্টেশনে জরুরি ঘোষণা। দয়া করে শান্ত থাকুন, প্ল্যাটফর্মের কিনারা থেকে দূরে থাকুন এবং রেল কর্মীদের নির্দেশ অনুসরণ করুন।"
                else -> "$stationName স্টেশনে আপনাকে স্বাগত। অনুগ্রহ করে হলুদ দাগের পিছনে দাঁড়ান এবং সাহায্যের জন্য স্টেশন মাস্টার অফিসে যোগাযোগ করুন।"
            }
            AppLanguage.HINDI -> when (type) {
                "ARRIVAL" -> "यात्रीगण कृपया ध्यान दें। गाड़ी संख्या $spacedNo, $trainName, कुछ ही समय में प्लेटफॉर्म क्रमांक $platform पर आ रही है।"
                "DEPARTURE" -> "कृपया ध्यान दें। प्लेटफॉर्म क्रमांक $platform पर खड़ी गाड़ी संख्या $spacedNo, $trainName, प्रस्थान करने के लिए तैयार है।"
                "PLATFORM_CHANGE" -> "यात्रीगण कृपया ध्यान दें। गाड़ी संख्या $spacedNo, $trainName, अपने निर्धारित प्लेटफॉर्म के स्थान पर प्लेटफॉर्म क्रमांक $platform पर आएगी।"
                "DELAY" -> "कृपया ध्यान दें। गाड़ी संख्या $spacedNo, $trainName, लगभग $delayMinutes मिनट की देरी से चल रही है। असुविधा के लिए खेद है।"
                "EMERGENCY" -> "$stationName स्टेशन पर आपातकालीन सूचना। कृपया शांत रहें, प्लेटफॉर्म किनारे से दूर रहें और रेल कर्मचारियों के निर्देशों का पालन करें।"
                else -> "$stationName स्टेशन में आपका स्वागत है। कृपया पीली रेखा के पीछे खड़े रहें और सहायता के लिए स्टेशन मास्टर कार्यालय से संपर्क करें।"
            }
        }
    }
}
