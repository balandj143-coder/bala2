package com.example.localization

fun bi(hi: String, en: String, lang: AppLang): String =
    if (lang == AppLang.HI) hi else en

object AppCopy {
    const val BRAND_NAME = "R.J COACHING CLASSES"
    const val TAGLINE = "Learn • Practice • Test • Succeed"
    const val TAGLINE_HI = "सीखें • अभ्यास करें • परीक्षा दें • सफल हों"
    const val OWNER_MOBILE = "8934926614"
    const val OWNER_EMAIL = "balandj143@gmail.com"
    const val FOUNDER_TITLE_HI = "संस्थापक एवं निदेशक • R.J Coaching Classes"
    const val FOUNDER_TITLE_EN = "Founder & Director • R.J Coaching Classes"

    fun homeTitle(lang: AppLang) = bi("डैशबोर्ड", "Dashboard", lang)
    fun testsTitle(lang: AppLang) = bi("टेस्ट सीरीज", "Test Series", lang)
    fun studyTitle(lang: AppLang) = bi("अध्ययन सामग्री", "Study Hub", lang)
    fun jobsTitle(lang: AppLang) = bi("जॉब अलर्ट", "Job Alerts", lang)
    fun profileTitle(lang: AppLang) = bi("प्रोफ़ाइल", "Profile", lang)
    fun adminTitle(lang: AppLang) = bi("एडमिन पैनल", "Admin Panel", lang)

    fun signInWithGoogle(lang: AppLang) =
        bi("Google से साइन इन करें", "Sign in with Google", lang)

    fun switchLanguage(lang: AppLang) =
        if (lang == AppLang.HI) "EN" else "हिंदी"

    fun startTest(lang: AppLang) = bi("टेस्ट शुरू करें", "Start Test", lang)
    fun submitTest(lang: AppLang) = bi("टेस्ट सबमिट करें", "Submit Test", lang)
    fun buyNow(price: Int, lang: AppLang) =
        bi("₹$price में अनलॉक करें", "Unlock for ₹$price", lang)
    fun unlocked(lang: AppLang) = bi("अनलॉक्ड", "Unlocked", lang)
    fun freeLabel(lang: AppLang) = bi("निःशुल्क", "FREE", lang)
}
