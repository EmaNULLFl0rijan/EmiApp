package hr.ferit.emanuelflorijan.emiapp.data

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.*

class DataRepository(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("life_notes_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    private val initialNotes = listOf(
        "Što više vjeruješ u sebe, više će ostali u tebe",
        "Što više stvari znaš, to je lakše učiti nove. Na što više načina učis, to bolje zapamtiš",
        "Sve što ne znaš je teško, svaki predmet je težak dok ga ne položiš",
        "Za dobar odnos s bliskom osobom potrebno je: Davanje, Briga, Odgovornost, Respekt i Znanje",
        "Svi bi htjeli biti na vrhu ali nitko ne voli raditi ono što je teško",
        "Koristi video igre kao nagradu a ne kao aktivnost!",
        "Imaj plan za svaki dan, živi u trenutku, koristi unutarnju motivaciju kad si loše",
        "Svrha života je konstantno poboljšanje",
        "Ako vizualiziraš korake do onoga što želiš jedino što trebaš je ponoviti ono što si vidio",
        "Najveća razlika između životinje i čovjeka je samokontrola, povećaj samokontrolu i postat ćeš veći čovjek",
        "Ako stalno učiš ono što ne znaš, znat ćeš više nego prije",
        "Imaš pristup informacijama i lakoću života kao nitko u povijesti, ne budi lijen",
        "Ugoda je dobra ali za sretan život treba ju se gotovo pa izbjegavati jer previše ugode čini te slabim i tuznim",
        "Sjeti se ovo je igra u kojoj moras biti najbolji",
        "Ako moliš da osvojiš maraton, očekuj patike a ne medalju",
        "Grijeh je pretjerivanje u bilo kojem komfortu ovoga svijeta",
        "Izuzetno je bitno da te komfort mobitela, igrica i ostalih stimulacija ne udalji od toga da vidis nered vlastite kuće",
        "Svijet nagradjuje onoga tko zivi u trenutku i dobro planira",
        "Budi najbolji jer zivot je kratak (CR7)",
        "Izbjegavaj komfort (Goggins)",
        "Znaj svoju biologiju tijela i uma (Huberman)",
        "Isprobavaj nove stvari dok nešto ne uspije (I. Gadzhi)",
        "Svakom radnjom koju napravis glasaš za osobu kojom ces postati (james clear)",
        "Covjek koji voli hodati, hodat ce dalje nego covjek koji voli odrediste",
        "Isti dio mozga procesira uzitak i bol. On trazi homeostazu. Trebamo osjecati bol da bi mogli osjecati uzitak i obrnuto.",
        "Postoji dio mozga koji raste kada radimo stvari koje ne zelimo, sužava se kada smo u komfortu. Manji je u pretilim ljudima. Povezan je s voljom za život.",
        "Uvijek ima nešto za raditi",
        "Ako ne znas upravljati sobom, netko će drugi upravljati tobom",
        "Vrijeme je najbitniji resurs",
        "Nisi ono što drugi misle da jesi niti si ono što ti misliš da jesi, ti si ono što tvoja djela pokazuju da jesi",
        "Najsretniji ljudi nisu oni koji se najviše opuštaju nego oni koji najviše testiraju svoje granice",
        "Sporo djelovanje je bolje nego prokrastinacija",
        "Muški rastu kroz izazove, žene kroz komplimente",
        "Ljudi umiru svaki dan iznenada. Nisi ovdje zauvijek. Živi svaki trenutak najbolje što možeš",
        "Aktivno razmišljanje o detaljima stvari rezultira boljem razumijevanju stvari. Ovo treba koristiti kada radiš plan i izbjegavati kada već imaš definiran plan.",
        "Pogledaj sjede tvojih starih. Te sjede imat ces i ti. Hoce li ti biti žao onoga što nisi radio",
        "Nije bitno trčiš li sporo, uvijek pobjeđuješ one koji ne trče",
        "Trebaš biti ljut kad si sam jer ti to daje energiju da rijesis svoje zadatke, a smiren kad su ljudi oko tebe jer te to cini manje sklonim svadji"
    )


    fun getNotes(): List<String> {
        val json = prefs.getString("user_notes", null)
        val userNotes: List<String> = if (json != null) {
            gson.fromJson(json, object : TypeToken<List<String>>() {}.type)
        } else {
            emptyList()
        }
        return initialNotes + userNotes
    }


    fun getCurrentRotatedNote(): String {
        val allNotes = getNotes()
        if (allNotes.isEmpty()) return "Nema bilješki."

        val lastTime = prefs.getLong("rotation_timestamp", 0)
        val currentTime = System.currentTimeMillis()
        val threeHoursMillis = 3 * 60 * 60 * 1000

        val indicesJson = prefs.getString("shuffled_indices", null)
        var indices: MutableList<Int> = if (indicesJson != null) {
            gson.fromJson(indicesJson, object : TypeToken<MutableList<Int>>() {}.type)
        } else {
            mutableListOf()
        }

        var pointer = prefs.getInt("current_pointer", 0)

        if (indices.size != allNotes.size) {
            indices = allNotes.indices.toMutableList().shuffled().toMutableList()
            pointer = 0
            saveIndices(indices, pointer, currentTime)
        }

        if (currentTime - lastTime > threeHoursMillis) {
            pointer++
            if (pointer >= indices.size) {
                indices = allNotes.indices.toMutableList().shuffled().toMutableList()
                pointer = 0
            }
            saveIndices(indices, pointer, currentTime)
        }

        val actualIndex = indices.getOrElse(pointer) { 0 }
        return allNotes.getOrElse(actualIndex) { allNotes[0] }
    }

    private fun saveIndices(indices: List<Int>, pointer: Int, timestamp: Long) {
        prefs.edit()
            .putString("shuffled_indices", gson.toJson(indices))
            .putInt("current_pointer", pointer)
            .putLong("rotation_timestamp", timestamp)
            .apply()
    }

    fun getTodos(): List<TodoItem> {
        val json = prefs.getString("todo_list", null) ?: return emptyList()
        return gson.fromJson(json, object : TypeToken<List<TodoItem>>() {}.type)
    }

    fun saveTodos(list: List<TodoItem>) {
        prefs.edit().putString("todo_list", gson.toJson(list)).apply()
    }

}

class DailyChallengesRepository(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("daily_challenges_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private val weekFormat = SimpleDateFormat("yyyy-ww", Locale.getDefault())

    // --- Random award button (ToDo screen) ---
    private companion object {
        private const val RANDOM_AWARD_LIMIT_PER_DAY = 3
        private const val KEY_RANDOM_AWARD_DATE = "random_award_date"
        private const val KEY_RANDOM_AWARD_COUNT = "random_award_count"

        private const val KEY_AWARDS_POOL_COMMON = "awards_pool_common"
        private const val KEY_AWARDS_POOL_RARE = "awards_pool_rare"
        private const val KEY_AWARDS_POOL_EPIC = "awards_pool_epic"
        private const val KEY_AWARDS_POOL_LEGENDARY = "awards_pool_legendary"
    }

    private fun ensureRandomAwardDailyReset() {
        val today = dateFormat.format(Date())
        val last = prefs.getString(KEY_RANDOM_AWARD_DATE, "")
        if (last != today) {
            prefs.edit()
                .putString(KEY_RANDOM_AWARD_DATE, today)
                .putInt(KEY_RANDOM_AWARD_COUNT, 0)
                .apply()
        }
    }

    // Pool of ~100 self-improvement challenges
    private val challengesPool = listOf(
        // Common (10-15 pts)
        Pair("Popij 2L vode", 10), Pair("Pojedi voćku", 10), Pair("Pospremi krevet", 10),
        Pair("10 dubokih udisaja", 10), Pair("Nasmij se sebi u ogledalu", 10), Pair("Istegni se 5 minuta", 15),
        Pair("Zapiši 1 stvar na kojoj si zahvalan/na", 15), Pair("Organiziraj svoj radni stol", 15), Pair("Poslušaj neku poticajnu pjesmu", 10),
        Pair("Umij se hladnom vodom", 10), Pair("Pospremi odjeću", 15), Pair("Danas bez slatkiša", 15),
        Pair("Ustani i prošetaj 2 minute", 10), Pair("Reci 'hvala' nekome", 10), Pair("Očisti mapu s preuzetim datotekama", 15),
        Pair("Idi stubama umjesto dizalom", 15), Pair("Očisti zube koncem", 15), Pair("Namaži kožu hidratantnom kremom", 10),
        Pair("Odjavi se s 3 neželjena e-maila", 15), Pair("Pročitaj 1 članak o samorazvoju", 15), Pair("Popij biljni čaj", 10),
        Pair("Sjedi s pravilnim držanjem 10 minuta", 15), Pair("Gledaj kroz prozor 2 minute", 10), Pair("Udijeli kompliment strancu", 15),
        Pair("Napravi 10 sklekova", 15), Pair("Napravi 20 čučnjeva", 15), Pair("Pojedi povrće uz ručak", 10), Pair("Obriši svoj mobitel", 10),
        Pair("Otvori prozore da uđe svjež zrak", 10), Pair("Pomazi životinju (ili gledaj slike slatkih životinja)", 10), Pair("Isprazni smeće", 10),
        Pair("Operi posuđe", 10), Pair("Očisti svoje ekrane", 10), Pair("Zapiši plan obaveza za sutra", 15),

        // Rare (20-25 pts)
        Pair("Meditiraj 10 minuta", 20), Pair("Pročitaj 10 stranica knjige", 20), Pair("Idi u šetnju 15 minuta", 20),
        Pair("Nauči 3 nove riječi na stranom jeziku", 20), Pair("Piši dnevnik 5 minuta", 20), Pair("Odradi 15-minutni kućni trening", 25),
        Pair("Napravi zdravi doručak", 25), Pair("Bez društvenih mreža do podneva", 25), Pair("Raščisti jednu ladicu", 25),
        Pair("Nazovi člana obitelji", 25), Pair("Poslušaj edukativni podcast", 20), Pair("Pregledaj svoj mjesečni budžet", 20),
        Pair("Isprobaj novi zdravi recept", 25), Pair("Odradi 20-minutnu jogu", 25), Pair("Napiši poruku zahvale", 20),
        Pair("Provedi 20 minuta učeći novu vještinu", 25), Pair("Nemoj se žaliti cijeli dan", 25), Pair("Pročitaj poglavlje knjige", 20),
        Pair("Planiraj odjevne kombinacije za tjedan", 20), Pair("Očisti ogledalo i umivaonik u kupaonici", 20), Pair("Ažuriraj svoj portfelj", 25),
        Pair("Pogledaj dokumentarac", 20), Pair("Istegni se prije spavanja", 20),
        Pair("Ostavi pozitivnu recenziju lokalnom poduzeću", 20), Pair("Danas pij samo vodu", 25), Pair("Idi u krevet 30 minuta ranije", 25),
        Pair("Zapiši 5 dugoročnih ciljeva", 20), Pair("Izbaci sve misli na papir/digitalno", 20), Pair("Ograniči vrijeme pred ekranom na 2 sata", 25),
        Pair("Jedi vegetarijanski cijeli dan", 25), Pair("Očisti hladnjak", 25), Pair("Popravi nešto pokvareno u kući", 25),

        // Epic (30-35 pts)
        Pair("Razgovaraj s prijateljem", 30), Pair("Idi na trčanje 30 minuta", 35), Pair("Pročitaj 30 stranica knjige", 30),
        Pair("Dubinski očisti spavaću sobu", 35), Pair("Bez nezdrave hrane cijeli dan", 35), Pair("Nauči novi koncept vezan uz karijeru", 30),
        Pair("Volontiraj ili pomogni nekome", 35), Pair("Provedi 1 sat bez tehnologije", 35), Pair("Skuhaj večeru od nule", 30),
        Pair("Odradi puni trening od 45 minuta", 35), Pair("Daj kompliment strancu", 35), Pair("Napiši pismo sebi u budućnosti", 30),
        Pair("Napravi detaljan tjedni raspored", 30), Pair("Izradi ploču s vizijom (vision board)", 30), Pair("Idi na vožnju biciklom", 30),
        Pair("Provedi dan potpuno bez šećera", 35), Pair("Isprobaj povremeni post (16:8)", 35), Pair("Pročitaj 50 stranica knjige", 40),
        Pair("Završi zadatak koji dugo odgađaš", 35), Pair("Slušaj audioknjigu 1 sat", 30), Pair("Meditiraj 20 minuta", 35),

        // Legendary (40-50 pts)
        Pair("Pripremi obroke za sutra", 40), Pair("Bez društvenih mreža 24 sata", 50), Pair("Odradi naporan trening od 1 sata", 45),
        Pair("Pročitaj cijelu kratku knjigu", 50), Pair("Bez ekrana 2 sata prije spavanja", 40), Pair("Bez ekrana 24 sata", 50), Pair("Tuširaj se hladnom vodom (barem 30s)", 45),
        Pair("Dubinski očisti cijelu kuću", 50), Pair("Završi veliki projekt", 50), Pair("Suoči se sa strahom ili teškim razgovorom", 50),
        Pair("Pretrči 5 kilometara", 50), Pair("Istraži neki biznis plan i napravi prvi korak", 50), Pair("Provedi cijeli dan na otvorenom", 45)
    )

    private val defaultCommonAwards = listOf(
        "Pojedi komadić čokolade", "15 min YouTubea", "Opusti se 15 min bez grižnje savjesti",
        "Čips", "kava/čaj", "Neki slatkiš", "10 min društvenih mreža", "Keksi",
        "20 min gledaj što želiš", "Gledaj 1 video na YT po želji"
    )

    private val defaultRareAwards = listOf(
        "1 sat videoigara", "Pogledaj 1 epizodu serije", "Pogledaj film", "Kupi si sitnicu (<5 eura)",
        "Preskoči manji kućanski posao", "Spavaj 30 min duže", "Priušti si dugu kupku",
        "Uzmi si čokoladicu", "Gledaj YT 1 sat po želji", "30 min igranja igara bez grižnje savjesti"
    )

    private val defaultEpicAwards = listOf(
        "Smiješ nešto nezdravo", "Naruči omiljenu dostavu hrane", "2 sata videoigara",
        "Kupi nešto što želiš (<20 eura)", "Pola sata Instagrama/TikToka", "Pogledaj epizodu serije",
        "Topla čokolada/Ledena kava", "Napravi kućni spa tretman", "Kupi novu knjigu/igru", "Pojedi cijelu čokoladu"
    )

    private val defaultLegendaryAwards = listOf(
        "Kupi tu skupu stvar koju želiš", "Cijeli dan igranja videoigara/gledanja serija",
        "Počasti se hranom iz restorana", "Burek i jogurt", "Potpuno slobodan dan od svih poslova",
        "Kupi novi komad odjeće/tehnike", "Pogledaj cijelu sezonu serije odjednom",
        "1h Tik Toka", "Burek", "Velika pizza samo za tebe"
    )

    private fun poolKeyFor(rarity: Rarity): String = when (rarity) {
        Rarity.COMMON -> KEY_AWARDS_POOL_COMMON
        Rarity.RARE -> KEY_AWARDS_POOL_RARE
        Rarity.EPIC -> KEY_AWARDS_POOL_EPIC
        Rarity.LEGENDARY -> KEY_AWARDS_POOL_LEGENDARY
    }

    private fun defaultPoolFor(rarity: Rarity): List<String> = when (rarity) {
        Rarity.COMMON -> defaultCommonAwards
        Rarity.RARE -> defaultRareAwards
        Rarity.EPIC -> defaultEpicAwards
        Rarity.LEGENDARY -> defaultLegendaryAwards
    }

    fun getAwardsPool(rarity: Rarity): List<String> {
        val key = poolKeyFor(rarity)
        val json = prefs.getString(key, null)
        val saved: List<String> = if (json != null) {
            gson.fromJson(json, object : TypeToken<List<String>>() {}.type) ?: emptyList()
        } else {
            emptyList()
        }

        // If nothing saved yet, return defaults (and also persist once so user edits start from defaults)
        if (json == null) {
            saveAwardsPool(rarity, defaultPoolFor(rarity))
            return defaultPoolFor(rarity)
        }

        return saved
    }

    fun saveAwardsPool(rarity: Rarity, list: List<String>) {
        val cleaned = list.map { it.trim() }.filter { it.isNotBlank() }
        prefs.edit().putString(poolKeyFor(rarity), gson.toJson(cleaned)).apply()
    }

    fun addAwardToPool(rarity: Rarity, text: String) {
        val cleaned = text.trim()
        if (cleaned.isBlank()) return
        val current = getAwardsPool(rarity).toMutableList()
        current.add(cleaned)
        saveAwardsPool(rarity, current)
    }

    fun updateAwardInPool(rarity: Rarity, index: Int, newText: String) {
        val cleaned = newText.trim()
        if (cleaned.isBlank()) return
        val current = getAwardsPool(rarity).toMutableList()
        if (index !in current.indices) return
        current[index] = cleaned
        saveAwardsPool(rarity, current)
    }

    fun removeAwardFromPool(rarity: Rarity, index: Int) {
        val current = getAwardsPool(rarity).toMutableList()
        if (index !in current.indices) return
        current.removeAt(index)
        saveAwardsPool(rarity, current)
    }

    init {
        checkResets()
    }

    private fun checkResets() {
        ensureRandomAwardDailyReset()
        val today = dateFormat.format(Date())
        val currentWeek = weekFormat.format(Date())

        val lastDate = prefs.getString("last_challenges_date", "")
        // Each new day: remove awards that were claimed/used yesterday (keep unclaimed ones)
        val lastAwardsCleanup = prefs.getString("last_awards_cleanup_date", "")
        if (lastAwardsCleanup != today) {
            val remaining = getEarnedAwards().filter { !it.isClaimed }
            saveEarnedAwards(remaining)
            prefs.edit().putString("last_awards_cleanup_date", today).apply()
        }
        if (lastDate != today) {
            generateNewChallenges()
            prefs.edit().putString("last_challenges_date", today).apply()
        }

        val lastWeek = prefs.getString("last_week_stamp", "")
        if (lastWeek != currentWeek) {
            val currentScore = prefs.getInt("weekly_score", 0)
            val bestScore = prefs.getInt("best_weekly_score", 0)
            if (currentScore > bestScore) {
                prefs.edit().putInt("best_weekly_score", currentScore).apply()
            }
            prefs.edit().putInt("weekly_score", 0).putString("last_week_stamp", currentWeek).apply()
        }
    }

    private fun generateNewChallenges() {
        val shuffled = challengesPool.shuffled()
        val dailyList = shuffled.take(7).map { DailyChallenge(text = it.first, points = it.second) }
        saveChallenges(dailyList)
    }

    fun forceReloadChallenges(): Boolean {
        val current = getChallenges()
        if (current.any { it.isDone }) return false
        generateNewChallenges()
        return true
    }

    fun getChallenges(): List<DailyChallenge> {
        val json = prefs.getString("daily_challenges", "[]")
        return gson.fromJson(json, object : TypeToken<List<DailyChallenge>>() {}.type) ?: emptyList()
    }

    private fun saveChallenges(list: List<DailyChallenge>) {
        prefs.edit().putString("daily_challenges", gson.toJson(list)).apply()
    }

    fun completeChallenge(challengeId: String) {
        val list = getChallenges().toMutableList()
        val index = list.indexOfFirst { it.id == challengeId }
        if (index != -1 && !list[index].isDone) {
            list[index].isDone = true
            saveChallenges(list)

            // Add points
            val currentScore = prefs.getInt("weekly_score", 0)
            prefs.edit().putInt("weekly_score", currentScore + list[index].points).apply()

            // Drop Award
            val rarity = when (list[index].points) {
                in 0..19 -> Rarity.COMMON
                in 20..29 -> Rarity.RARE
                in 30..39 -> Rarity.EPIC
                else -> Rarity.LEGENDARY
            }

            val pool = getAwardsPool(rarity)
            val awardText = pool.randomOrNull() ?: "Nagrada (${rarity.name})"

            val newAward = EarnedAward(text = awardText, rarity = rarity)
            val awards = getEarnedAwards().toMutableList()
            awards.add(newAward)
            saveEarnedAwards(awards)

            incrementStreak()
        }
    }

    fun getEarnedAwards(): List<EarnedAward> {
        val json = prefs.getString("earned_awards", "[]")
        return gson.fromJson(json, object : TypeToken<List<EarnedAward>>() {}.type) ?: emptyList()
    }

    fun getRandomAwardRemainingToday(): Int {
        ensureRandomAwardDailyReset()
        val used = prefs.getInt(KEY_RANDOM_AWARD_COUNT, 0)
        return (RANDOM_AWARD_LIMIT_PER_DAY - used).coerceAtLeast(0)
    }

    fun rollRandomAwardFromButton(): EarnedAward? {
        ensureRandomAwardDailyReset()

        val used = prefs.getInt(KEY_RANDOM_AWARD_COUNT, 0)
        if (used >= RANDOM_AWARD_LIMIT_PER_DAY) return null

        // Probabilities: common 50%, rare 25%, epic 20%, legendary 5%
        val roll = (1..100).random()
        val rarity = when {
            roll <= 50 -> Rarity.COMMON
            roll <= 75 -> Rarity.RARE
            roll <= 95 -> Rarity.EPIC
            else -> Rarity.LEGENDARY
        }

        val pool = getAwardsPool(rarity)
        val awardText = pool.randomOrNull() ?: "Nagrada (${rarity.name})"

        val newAward = EarnedAward(text = awardText, rarity = rarity)
        val awards = getEarnedAwards().toMutableList()
        awards.add(newAward)
        saveEarnedAwards(awards)

        prefs.edit().putInt(KEY_RANDOM_AWARD_COUNT, used + 1).apply()

        return newAward
    }

    private fun saveEarnedAwards(list: List<EarnedAward>) {
        prefs.edit().putString("earned_awards", gson.toJson(list)).apply()
    }

    fun claimAward(awardId: String) {
        val list = getEarnedAwards().toMutableList()
        val index = list.indexOfFirst { it.id == awardId }
        if (index != -1 && !list[index].isClaimed) {
            list[index].isClaimed = true
            saveEarnedAwards(list)
        }
    }

    fun getWeeklyScore() = prefs.getInt("weekly_score", 0)
    fun getBestScore() = prefs.getInt("best_weekly_score", 0)
    fun getStreak() = prefs.getInt("scorestreak", 0)

    fun incrementStreak() {
        val today = dateFormat.format(Date())
        val lastFinished = prefs.getString("last_streak_date", "")

        if (lastFinished != today) {
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, -1)
            val yesterday = dateFormat.format(cal.time)

            var currentStreak = prefs.getInt("scorestreak", 0)
            if (lastFinished == yesterday) {
                currentStreak++
            } else {
                currentStreak = 1
            }

            prefs.edit()
                .putString("last_streak_date", today)
                .putInt("scorestreak", currentStreak)
                .apply()
        }
    }
}

