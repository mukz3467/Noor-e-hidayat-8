package com.example.ui.screens

import androidx.annotation.DrawableRes
import com.example.R
import java.util.Locale

/**
 * Context-matched 3D artwork resolver for all 15 More Hub features.
 * Maps topics, books, prayers, prophets, Hajj rituals, Seerah chapters, Asma ul Husna,
 * Duas, Hijri events, Zakat wealth, Shifa categories, and Ramadan sections to cohesive
 * emerald-and-gold 3D studio drawables.
 */
object MoreFeaturesVisualThemeResolver {

    @DrawableRes
    fun resolveHadithArtwork(titleOrTopic: String, collection: String = ""): Int {
        val text = "$titleOrTopic $collection".lowercase(Locale.ROOT)
        return when {
            text.contains("revelation") || text.contains("wahy") || text.contains("faith") || text.contains("belief") || text.contains("iman") -> R.drawable.img_quran_theme_nur_light_3d
            text.contains("knowledge") || text.contains("ilm") || text.contains("quran") || text.contains("tafseer") || text.contains("tafsir") -> R.drawable.img_learn_tajweed_qaida_3d
            text.contains("ablution") || text.contains("wudu") || text.contains("ghusl") || text.contains("purif") || text.contains("tahar") || text.contains("tayammum") || text.contains("menstru") -> R.drawable.img_learn_wudu_taharah_3d
            text.contains("prayer") || text.contains("salah") || text.contains("salat") || text.contains("adhan") || text.contains("mosque") || text.contains("jumuah") || text.contains("friday") || text.contains("tahajjud") || text.contains("witr") -> R.drawable.img_btn_prayer_times_3d
            text.contains("zakat") || text.contains("charity") || text.contains("sadaq") || text.contains("spend") -> R.drawable.img_btn_zakat_3d
            text.contains("fast") || text.contains("sawm") || text.contains("ramadan") || text.contains("tarawih") || text.contains("qadr") || text.contains("itikaf") -> R.drawable.img_btn_ramadan_3d
            text.contains("hajj") || text.contains("umrah") || text.contains("pilgrim") || text.contains("makkah") || text.contains("kaaba") -> R.drawable.img_kaaba_header
            text.contains("madinah") || text.contains("medina") || text.contains("virtues of the prophet") || text.contains("companions") || text.contains("expedition") || text.contains("maghazi") -> R.drawable.img_ott_seerah_madinah
            text.contains("sale") || text.contains("trade") || text.contains("business") || text.contains("bargain") || text.contains("hire") || text.contains("loan") || text.contains("debt") || text.contains("partnership") || text.contains("contract") -> R.drawable.img_biz_contracts_3d
            text.contains("agricult") || text.contains("water") || text.contains("land") || text.contains("mortgag") -> R.drawable.img_biz_real_estate_agri_3d
            text.contains("inherit") || text.contains("faraid") || text.contains("will") || text.contains("wasiy") || text.contains("gift") -> R.drawable.img_huqooq_inheritance_faraid_3d
            text.contains("marriage") || text.contains("nikah") || text.contains("divorce") || text.contains("parent") || text.contains("family") || text.contains("suckling") || text.contains("women") -> R.drawable.img_huqooq_family_parents_3d
            text.contains("manner") || text.contains("adab") || text.contains("virtue") || text.contains("birr") || text.contains("kind") || text.contains("neighbor") || text.contains("greeting") -> R.drawable.img_huqooq_society_akhlaq_3d
            text.contains("medicine") || text.contains("patient") || text.contains("sick") || text.contains("ruqyah") || text.contains("heal") -> R.drawable.img_btn_shifa_3d
            text.contains("invoc") || text.contains("supplic") || text.contains("dua") || text.contains("dhikr") || text.contains("repent") || text.contains("istighfar") -> R.drawable.img_btn_duas_3d
            text.contains("prophet") || text.contains("anbiya") -> R.drawable.img_ott_stories_prophets
            text.contains("creation") || text.contains("eclipse") || text.contains("night") || text.contains("dream") || text.contains("destiny") || text.contains("qadar") -> R.drawable.img_quran_theme_cosmos_3d
            text.contains("paradise") || text.contains("jannah") || text.contains("soften") || text.contains("riqaq") -> R.drawable.img_quran_theme_paradise_3d
            text.contains("judg") || text.contains("afflict") || text.contains("fitan") || text.contains("oath") || text.contains("blood") || text.contains("penal") || text.contains("hudud") -> R.drawable.img_quran_theme_hereafter_scales_3d
            text.contains("rain") || text.contains("istisqa") || text.contains("travel") -> R.drawable.img_quran_theme_ocean_rain_3d
            text.contains("muslim") -> R.drawable.img_btn_hadith_3d
            else -> R.drawable.img_btn_hadith_3d
        }
    }

    @DrawableRes
    fun resolveDuaArtwork(categoryOrTitle: String): Int {
        val text = categoryOrTitle.lowercase(Locale.ROOT)
        return when {
            text.contains("morning") || text.contains("fajr") || text.contains("wake") || text.contains("dawn") || text.contains("subah") -> R.drawable.img_quran_theme_dawn_mercy_3d
            text.contains("evening") || text.contains("night") || text.contains("sleep") || text.contains("shaam") || text.contains("bed") -> R.drawable.img_quran_theme_cosmos_3d
            text.contains("quran") || text.contains("rabbana") || text.contains("knowledge") || text.contains("ilm") || text.contains("study") -> R.drawable.img_btn_quran_3d
            text.contains("wudu") || text.contains("ablution") || text.contains("bath") || text.contains("toilet") || text.contains("clean") -> R.drawable.img_learn_wudu_taharah_3d
            text.contains("salah") || text.contains("prayer") || text.contains("mosque") || text.contains("masjid") || text.contains("adhan") || text.contains("azan") -> R.drawable.img_btn_prayer_times_3d
            text.contains("travel") || text.contains("safar") || text.contains("journey") || text.contains("rain") || text.contains("weather") || text.contains("wind") -> R.drawable.img_quran_theme_ocean_rain_3d
            text.contains("home") || text.contains("family") || text.contains("parent") || text.contains("marriage") || text.contains("child") || text.contains("food") || text.contains("eat") || text.contains("meal") -> R.drawable.img_huqooq_family_parents_3d
            text.contains("hajj") || text.contains("umrah") || text.contains("tawaf") || text.contains("arafat") || text.contains("talbiyah") -> R.drawable.img_kaaba_header
            text.contains("ramadan") || text.contains("fast") || text.contains("iftar") || text.contains("suhoor") || text.contains("qadr") -> R.drawable.img_btn_ramadan_3d
            text.contains("health") || text.contains("sick") || text.contains("shifa") || text.contains("ruqyah") || text.contains("heal") || text.contains("pain") || text.contains("protect") -> R.drawable.img_btn_shifa_3d
            text.contains("forgiv") || text.contains("istighfar") || text.contains("tawbah") || text.contains("repent") || text.contains("mercy") -> R.drawable.img_quran_theme_dawn_mercy_3d
            text.contains("anxiety") || text.contains("distress") || text.contains("grief") || text.contains("hardship") || text.contains("patience") || text.contains("debt") -> R.drawable.img_quran_theme_mountains_3d
            text.contains("rizq") || text.contains("sustenance") || text.contains("wealth") || text.contains("market") -> R.drawable.img_biz_finance_banking_3d
            text.contains("jannah") || text.contains("paradise") || text.contains("gratitude") || text.contains("thank") -> R.drawable.img_quran_theme_paradise_3d
            text.contains("funeral") || text.contains("grave") || text.contains("deceased") || text.contains("hereafter") -> R.drawable.img_quran_theme_hereafter_scales_3d
            text.contains("istikhara") || text.contains("guidance") || text.contains("light") -> R.drawable.img_quran_theme_nur_light_3d
            else -> R.drawable.img_btn_duas_3d
        }
    }

    @DrawableRes
    fun resolveTasbeehArtwork(dhikrTextOrId: String): Int {
        val text = dhikrTextOrId.lowercase(Locale.ROOT)
        return when {
            text.contains("subhan") || text.contains("سبحان") -> R.drawable.img_btn_tasbeeh_3d
            text.contains("alhamd") || text.contains("الحمد") -> R.drawable.img_quran_theme_paradise_3d
            text.contains("akbar") || text.contains("أكبر") || text.contains("اكبر") -> R.drawable.img_quran_theme_cosmos_3d
            text.contains("istighfar") || text.contains("astaghfir") || text.contains("أستغفر") || text.contains("استغفر") -> R.drawable.img_quran_theme_dawn_mercy_3d
            text.contains("durood") || text.contains("salawat") || text.contains("صل") -> R.drawable.img_ott_seerah_madinah
            text.contains("la ilaha") || text.contains("tahlil") || text.contains("إله إلا") -> R.drawable.img_quran_theme_nur_light_3d
            text.contains("hawqala") || text.contains("la hawla") || text.contains("حول ولا") -> R.drawable.img_quran_theme_mountains_3d
            else -> R.drawable.img_btn_tasbeeh_3d
        }
    }

    @DrawableRes
    fun resolvePrayerArtwork(prayerKey: String): Int {
        val key = prayerKey.lowercase(Locale.ROOT)
        return when {
            key.contains("fajr") || key.contains("فجر") -> R.drawable.img_quran_theme_dawn_mercy_3d
            key.contains("sunrise") || key.contains("shuruq") || key.contains("طلوع") -> R.drawable.img_quran_theme_nur_light_3d
            key.contains("dhuhr") || key.contains("zuhr") || key.contains("ظهر") -> R.drawable.img_btn_prayer_times_3d
            key.contains("asr") || key.contains("عصر") -> R.drawable.img_quran_theme_mountains_3d
            key.contains("maghrib") || key.contains("مغرب") -> R.drawable.img_quran_theme_prophetic_valley_3d
            key.contains("isha") || key.contains("عشاء") || key.contains("witr") || key.contains("وتر") -> R.drawable.img_quran_theme_cosmos_3d
            else -> R.drawable.img_btn_prayer_times_3d
        }
    }

    @DrawableRes
    fun resolveZakatArtwork(sectionKey: String): Int {
        val key = sectionKey.lowercase(Locale.ROOT)
        return when {
            key.contains("summary") || key.contains("result") || key.contains("payable") -> R.drawable.img_btn_zakat_3d
            key.contains("gold") || key.contains("silver") || key.contains("nisab") || key.contains("metal") -> R.drawable.img_biz_finance_banking_3d
            key.contains("business") || key.contains("trade") || key.contains("stock") || key.contains("invest") -> R.drawable.img_biz_trade_logistics_3d
            key.contains("agri") || key.contains("property") || key.contains("real") -> R.drawable.img_biz_real_estate_agri_3d
            key.contains("contract") || key.contains("debt") || key.contains("liabil") -> R.drawable.img_biz_contracts_3d
            else -> R.drawable.img_btn_zakat_3d
        }
    }

    @DrawableRes
    fun resolveHijriArtwork(monthOrEvent: String): Int {
        val text = monthOrEvent.lowercase(Locale.ROOT)
        return when {
            text.contains("ramadan") || text.contains("ramazan") || text.contains("qadr") || text.contains("fitr") || text.contains("رمضان") -> R.drawable.img_btn_ramadan_3d
            text.contains("hijjah") || text.contains("hajj") || text.contains("arafah") || text.contains("adha") || text.contains("ذو الحجة") -> R.drawable.img_kaaba_header
            text.contains("rabi") || text.contains("mawlid") || text.contains("rab") -> R.drawable.img_ott_seerah_madinah
            text.contains("rajab") || text.contains("isra") || text.contains("miraj") -> R.drawable.img_quran_theme_cosmos_3d
            text.contains("shaban") || text.contains("sha'ban") || text.contains("baraa") -> R.drawable.img_quran_theme_nur_light_3d
            text.contains("muharram") || text.contains("ashura") || text.contains("new year") -> R.drawable.img_ott_islamic_history
            text.contains("shawwal") -> R.drawable.img_quran_theme_paradise_3d
            else -> R.drawable.img_btn_calendar_3d
        }
    }

    @DrawableRes
    fun resolveBookmarkArtwork(typeName: String): Int {
        val key = typeName.lowercase(Locale.ROOT)
        return when {
            key.contains("quran") || key.contains("ayah") || key.contains("surah") -> R.drawable.img_btn_quran_3d
            key.contains("hadith") -> R.drawable.img_btn_hadith_3d
            key.contains("dua") -> R.drawable.img_btn_duas_3d
            else -> R.drawable.img_btn_bookmarks_3d
        }
    }

    @DrawableRes
    fun resolveAsmaArtwork(index: Int, nameOrMeaning: String = ""): Int {
        val text = nameOrMeaning.lowercase(Locale.ROOT)
        return when {
            text.contains("merc") || text.contains("rahman") || text.contains("rahim") || text.contains("forgiv") || text.contains("ghaf") || text.contains("tawwab") || text.contains("afuw") -> R.drawable.img_quran_theme_dawn_mercy_3d
            text.contains("light") || text.contains("nur") || text.contains("guid") || text.contains("hadi") || text.contains("truth") || text.contains("haqq") -> R.drawable.img_quran_theme_nur_light_3d
            text.contains("creat") || text.contains("khaliq") || text.contains("king") || text.contains("malik") || text.contains("majest") || text.contains("eternal") || text.contains("first") || text.contains("last") -> R.drawable.img_quran_theme_cosmos_3d
            text.contains("provid") || text.contains("razzaq") || text.contains("generous") || text.contains("karim") || text.contains("peace") || text.contains("salam") || text.contains("loving") || text.contains("wadud") -> R.drawable.img_quran_theme_paradise_3d
            text.contains("just") || text.contains("adl") || text.contains("judge") || text.contains("hakam") || text.contains("reckon") || text.contains("hasib") -> R.drawable.img_quran_theme_hereafter_scales_3d
            text.contains("strong") || text.contains("qawi") || text.contains("mighty") || text.contains("aziz") || text.contains("firm") || text.contains("matin") || text.contains("patient") || text.contains("sabur") -> R.drawable.img_quran_theme_mountains_3d
            text.contains("life") || text.contains("hayy") || text.contains("sustainer") || text.contains("qayyum") || text.contains("expan") -> R.drawable.img_quran_theme_ocean_rain_3d
            else -> when (index % 5) {
                0 -> R.drawable.img_btn_asma_3d
                1 -> R.drawable.img_quran_theme_nur_light_3d
                2 -> R.drawable.img_quran_theme_cosmos_3d
                3 -> R.drawable.img_quran_theme_dawn_mercy_3d
                else -> R.drawable.img_quran_theme_paradise_3d
            }
        }
    }

    @DrawableRes
    fun resolveHajjArtwork(tabOrStep: String): Int {
        val text = tabOrStep.lowercase(Locale.ROOT)
        return when {
            text.contains("ihram") || text.contains("miqat") || text.contains("ghusl") || text.contains("clean") -> R.drawable.img_learn_wudu_taharah_3d
            text.contains("tawaf") || text.contains("kaaba") || text.contains("haram") || text.contains("umrah") || text.contains("intro") -> R.drawable.img_kaaba_header
            text.contains("araf") || text.contains("mina") || text.contains("muzdalifah") || text.contains("safa") || text.contains("marwah") || text.contains("jamarat") || text.contains("sai") -> R.drawable.img_quran_theme_mountains_3d
            text.contains("madinah") || text.contains("medina") || text.contains("nabawi") || text.contains("ziyarah") -> R.drawable.img_ott_seerah_madinah
            text.contains("dua") || text.contains("talbiyah") -> R.drawable.img_btn_duas_3d
            text.contains("practical") || text.contains("pack") || text.contains("tip") || text.contains("checklist") -> R.drawable.img_makkah_madinah_hero
            else -> R.drawable.img_kaaba_header
        }
    }

    @DrawableRes
    fun resolveProphetArtwork(prophetIdOrName: String): Int {
        val text = prophetIdOrName.lowercase(Locale.ROOT)
        return when {
            text.contains("adam") || text.contains("idris") || text.contains("sulaiman") || text.contains("sulayman") || text.contains("solomon") -> R.drawable.img_quran_theme_paradise_3d
            text.contains("nuh") || text.contains("noah") || text.contains("yunus") || text.contains("jonah") -> R.drawable.img_quran_theme_ocean_rain_3d
            text.contains("ibrahim") || text.contains("abraham") || text.contains("ismail") || text.contains("ishmael") || text.contains("ishaq") -> R.drawable.img_kaaba_header
            text.contains("musa") || text.contains("moses") || text.contains("harun") || text.contains("aaron") || text.contains("ayyub") || text.contains("job") || text.contains("dawud") || text.contains("david") -> R.drawable.img_quran_theme_mountains_3d
            text.contains("yusuf") || text.contains("joseph") || text.contains("yaqub") || text.contains("jacob") -> R.drawable.img_quran_theme_cosmos_3d
            text.contains("isa") || text.contains("jesus") || text.contains("yahya") || text.contains("zakariya") -> R.drawable.img_quran_theme_nur_light_3d
            text.contains("muhammad") -> R.drawable.img_ott_seerah_madinah
            text.contains("hud") || text.contains("salih") || text.contains("shuayb") || text.contains("shuaib") || text.contains("lut") || text.contains("ilyas") || text.contains("alyasa") || text.contains("dhul") -> R.drawable.img_quran_theme_prophetic_valley_3d
            else -> R.drawable.img_ott_stories_prophets
        }
    }

    @DrawableRes
    fun resolveSeerahArtwork(chapterOrEra: String): Int {
        val text = chapterOrEra.lowercase(Locale.ROOT)
        return when {
            text.contains("makk") || text.contains("mecc") || text.contains("birth") || text.contains("kaaba") || text.contains("fath") || text.contains("conquest") || text.contains("farewell") -> R.drawable.img_kaaba_header
            text.contains("revelation") || text.contains("hira") || text.contains("iqra") || text.contains("isra") || text.contains("miraj") -> R.drawable.img_quran_theme_nur_light_3d
            text.contains("hijra") || text.contains("migration") || text.contains("cave") || text.contains("thawr") || text.contains("taif") || text.contains("abyssinia") -> R.drawable.img_quran_theme_prophetic_valley_3d
            text.contains("madin") || text.contains("medin") || text.contains("masjid") || text.contains("brotherhood") || text.contains("charter") || text.contains("nabawi") -> R.drawable.img_ott_seerah_madinah
            text.contains("badr") || text.contains("uhud") || text.contains("khandaq") || text.contains("trench") || text.contains("hudaybiyyah") || text.contains("treaty") -> R.drawable.img_ott_islamic_history
            text.contains("family") || text.contains("character") || text.contains("akhlaq") || text.contains("mercy") -> R.drawable.img_huqooq_society_akhlaq_3d
            else -> R.drawable.img_ott_seerah_madinah
        }
    }

    @DrawableRes
    fun resolveRamadanArtwork(sectionOrDay: String): Int {
        val text = sectionOrDay.lowercase(Locale.ROOT)
        return when {
            text.contains("suhoor") || text.contains("sehri") || text.contains("fajr") || text.contains("dawn") -> R.drawable.img_quran_theme_dawn_mercy_3d
            text.contains("iftar") || text.contains("maghrib") || text.contains("sunset") -> R.drawable.img_quran_theme_prophetic_valley_3d
            text.contains("qadr") || text.contains("tarawih") || text.contains("night") || text.contains("ashra_3") -> R.drawable.img_quran_theme_cosmos_3d
            text.contains("quran") || text.contains("khatam") || text.contains("juz") -> R.drawable.img_btn_quran_3d
            text.contains("dua") || text.contains("deed") -> R.drawable.img_btn_duas_3d
            text.contains("charity") || text.contains("zakat") || text.contains("fitr") -> R.drawable.img_btn_zakat_3d
            text.contains("alarm") || text.contains("reminder") -> R.drawable.img_btn_prayer_times_3d
            else -> R.drawable.img_btn_ramadan_3d
        }
    }

    @DrawableRes
    fun resolveMissedSalahArtwork(prayerOrSection: String): Int {
        val text = prayerOrSection.lowercase(Locale.ROOT)
        return when {
            text.contains("fajr") -> R.drawable.img_quran_theme_dawn_mercy_3d
            text.contains("dhuhr") || text.contains("zuhr") -> R.drawable.img_btn_prayer_times_3d
            text.contains("asr") -> R.drawable.img_quran_theme_mountains_3d
            text.contains("maghrib") -> R.drawable.img_quran_theme_prophetic_valley_3d
            text.contains("isha") || text.contains("witr") -> R.drawable.img_quran_theme_cosmos_3d
            text.contains("fast") || text.contains("roza") || text.contains("sawm") -> R.drawable.img_btn_ramadan_3d
            text.contains("calc") || text.contains("plan") -> R.drawable.img_btn_calendar_3d
            else -> R.drawable.img_btn_missed_salah_3d
        }
    }

    @DrawableRes
    fun resolveShifaArtwork(categoryOrTitle: String): Int {
        val text = categoryOrTitle.lowercase(Locale.ROOT)
        return when {
            text.contains("ruqyah") || text.contains("quran") || text.contains("fatiha") || text.contains("kursi") || text.contains("muawwidh") -> R.drawable.img_btn_shifa_3d
            text.contains("anxiety") || text.contains("stress") || text.contains("heart") || text.contains("peace") || text.contains("sakina") -> R.drawable.img_quran_theme_dawn_mercy_3d
            text.contains("evil") || text.contains("nazar") || text.contains("protect") || text.contains("shield") -> R.drawable.img_quran_theme_nur_light_3d
            text.contains("sleep") || text.contains("night") -> R.drawable.img_quran_theme_cosmos_3d
            text.contains("prophetic") || text.contains("sunnah") || text.contains("honey") || text.contains("black seed") || text.contains("tibb") -> R.drawable.img_quran_theme_paradise_3d
            text.contains("pain") || text.contains("illness") || text.contains("fever") || text.contains("sick") -> R.drawable.img_btn_duas_3d
            else -> R.drawable.img_btn_shifa_3d
        }
    }
}
