package com.example.data.model

enum class EmojiCategory(
    val id: String,
    val title: String,
    val tabIcon: String
) {
    RECENT("recent", "Recent", "🕒"),
    SMILEYS("smileys", "Smileys", "😀"),
    LOVE("love", "Love", "❤️"),
    GESTURES("gestures", "Gestures", "👍"),
    SYMBOLS("symbols", "Symbols", "✨"),
    NATURE("nature", "Nature", "🌿"),
    FOOD("food", "Food", "🍕"),
    ACTIVITIES("activities", "Sports", "⚽"),
    TRAVEL("travel", "Travel", "✈️"),
    OBJECTS("objects", "Objects", "💡"),
    FLAGS("flags", "Flags", "🇧🇩")
}

data class EmojiItem(
    val emoji: String,
    val name: String,
    val category: EmojiCategory,
    val keywords: List<String>
)

/**
 * Lightweight, 100% offline Unicode emoji catalog organized into pure-Compose
 * category tabs (Recent, Smileys, Love, Gestures, Symbols, and more) with keyword search.
 */
object EmojiCatalog {

    val browsableCategories: List<EmojiCategory> = EmojiCategory.entries

    val allEmojis: List<EmojiItem> = listOf(
        // --- Smileys ---
        EmojiItem("😀", "grinning face", EmojiCategory.SMILEYS, listOf("happy", "smile", "grin", "joy")),
        EmojiItem("😃", "grinning big eyes", EmojiCategory.SMILEYS, listOf("happy", "smile", "cheerful")),
        EmojiItem("😄", "grinning smiling eyes", EmojiCategory.SMILEYS, listOf("happy", "laugh", "joy", "hashi")),
        EmojiItem("😁", "beaming face", EmojiCategory.SMILEYS, listOf("grin", "teeth", "smile")),
        EmojiItem("😅", "grinning sweat", EmojiCategory.SMILEYS, listOf("nervous", "relief", "phew", "laugh")),
        EmojiItem("🤣", "rolling on floor laughing", EmojiCategory.SMILEYS, listOf("rofl", "lol", "haha", "funny")),
        EmojiItem("😂", "tears of joy", EmojiCategory.SMILEYS, listOf("lol", "laugh", "cry", "funny", "haha")),
        EmojiItem("🙂", "slightly smiling face", EmojiCategory.SMILEYS, listOf("smile", "calm", "ok")),
        EmojiItem("😉", "winking face", EmojiCategory.SMILEYS, listOf("wink", "flirt", "playful")),
        EmojiItem("😊", "smiling eyes blush", EmojiCategory.SMILEYS, listOf("blush", "smile", "warm", "happy")),
        EmojiItem("😇", "smiling halo angel", EmojiCategory.SMILEYS, listOf("angel", "innocent", "blessed")),
        EmojiItem("🥰", "smiling hearts", EmojiCategory.SMILEYS, listOf("love", "adore", "crush", "heart", "valobasha")),
        EmojiItem("😍", "heart eyes", EmojiCategory.SMILEYS, listOf("love", "heart", "wow", "beautiful", "sundor")),
        EmojiItem("🤩", "star struck", EmojiCategory.SMILEYS, listOf("wow", "excited", "star", "amazing")),
        EmojiItem("😘", "blowing a kiss", EmojiCategory.SMILEYS, listOf("kiss", "love", "muah")),
        EmojiItem("😋", "savoring food", EmojiCategory.SMILEYS, listOf("yum", "tasty", "delicious", "tongue")),
        EmojiItem("😜", "winking tongue", EmojiCategory.SMILEYS, listOf("silly", "crazy", "wink", "joke")),
        EmojiItem("🤪", "zany face", EmojiCategory.SMILEYS, listOf("crazy", "goofy", "wild")),
        EmojiItem("😎", "sunglasses cool", EmojiCategory.SMILEYS, listOf("cool", "swag", "chill", "shades")),
        EmojiItem("🤓", "nerd face", EmojiCategory.SMILEYS, listOf("smart", "glasses", "geek", "study")),
        EmojiItem("🥳", "partying face", EmojiCategory.SMILEYS, listOf("party", "celebrate", "birthday", "congrats")),
        EmojiItem("🤗", "hugging face", EmojiCategory.SMILEYS, listOf("hug", "warm", "support")),
        EmojiItem("🤔", "thinking face", EmojiCategory.SMILEYS, listOf("think", "hmm", "wonder", "question")),
        EmojiItem("🤫", "shushing face", EmojiCategory.SMILEYS, listOf("quiet", "secret", "shh")),
        EmojiItem("🤭", "hand over mouth", EmojiCategory.SMILEYS, listOf("oops", "giggle", "shy")),
        EmojiItem("😐", "neutral face", EmojiCategory.SMILEYS, listOf("meh", "blank", "poker")),
        EmojiItem("🙄", "rolling eyes", EmojiCategory.SMILEYS, listOf("eyeroll", "annoyed", "sarcastic")),
        EmojiItem("😬", "grimacing face", EmojiCategory.SMILEYS, listOf("awkward", "yikes", "eek")),
        EmojiItem("😌", "relieved face", EmojiCategory.SMILEYS, listOf("peace", "calm", "relief")),
        EmojiItem("😴", "sleeping face", EmojiCategory.SMILEYS, listOf("sleep", "tired", "zzz", "ghoom")),
        EmojiItem("😷", "medical mask", EmojiCategory.SMILEYS, listOf("sick", "mask", "doctor")),
        EmojiItem("🤒", "thermometer sick", EmojiCategory.SMILEYS, listOf("fever", "ill", "sick")),
        EmojiItem("🤯", "exploding head", EmojiCategory.SMILEYS, listOf("mindblown", "shocked", "wow")),
        EmojiItem("😱", "screaming fear", EmojiCategory.SMILEYS, listOf("scared", "omg", "shock")),
        EmojiItem("😢", "crying face", EmojiCategory.SMILEYS, listOf("sad", "tear", "cry", "kanna")),
        EmojiItem("😭", "loudly crying", EmojiCategory.SMILEYS, listOf("sob", "sad", "cry", "tears")),
        EmojiItem("😤", "steam from nose", EmojiCategory.SMILEYS, listOf("angry", "proud", "huff")),
        EmojiItem("😡", "pouting angry", EmojiCategory.SMILEYS, listOf("mad", "angry", "rage", "raag")),
        EmojiItem("🥺", "pleading face", EmojiCategory.SMILEYS, listOf("please", "puppy", "cute", "plz")),
        EmojiItem("🥹", "holding back tears", EmojiCategory.SMILEYS, listOf("touched", "emotional", "grateful")),
        EmojiItem("💀", "skull", EmojiCategory.SMILEYS, listOf("dead", "lol", "skull", "spooky")),
        EmojiItem("👻", "ghost", EmojiCategory.SMILEYS, listOf("boo", "halloween", "spooky")),
        EmojiItem("🤖", "robot", EmojiCategory.SMILEYS, listOf("ai", "bot", "tech", "robot")),

        // --- Love ---
        EmojiItem("❤️", "red heart", EmojiCategory.LOVE, listOf("love", "heart", "valobasha", "romance")),
        EmojiItem("🩷", "pink heart", EmojiCategory.LOVE, listOf("love", "pink", "cute")),
        EmojiItem("🧡", "orange heart", EmojiCategory.LOVE, listOf("love", "orange", "warm")),
        EmojiItem("💛", "yellow heart", EmojiCategory.LOVE, listOf("love", "gold", "friendship")),
        EmojiItem("💚", "green heart", EmojiCategory.LOVE, listOf("love", "green", "nature")),
        EmojiItem("🩵", "light blue heart", EmojiCategory.LOVE, listOf("love", "sky", "blue")),
        EmojiItem("💙", "blue heart", EmojiCategory.LOVE, listOf("love", "blue", "trust")),
        EmojiItem("💜", "purple heart", EmojiCategory.LOVE, listOf("love", "purple", "army")),
        EmojiItem("🖤", "black heart", EmojiCategory.LOVE, listOf("love", "black", "dark")),
        EmojiItem("🤍", "white heart", EmojiCategory.LOVE, listOf("love", "pure", "white")),
        EmojiItem("💔", "broken heart", EmojiCategory.LOVE, listOf("sad", "breakup", "pain")),
        EmojiItem("❤️‍🔥", "heart on fire", EmojiCategory.LOVE, listOf("passion", "love", "fire")),
        EmojiItem("💕", "two hearts", EmojiCategory.LOVE, listOf("love", "cute", "romance")),
        EmojiItem("💖", "sparkling heart", EmojiCategory.LOVE, listOf("love", "sparkle", "shiny")),
        EmojiItem("💘", "heart with arrow", EmojiCategory.LOVE, listOf("cupid", "crush", "love")),
        EmojiItem("🫶", "heart hands", EmojiCategory.LOVE, listOf("love", "care", "heart")),
        EmojiItem("💋", "kiss mark", EmojiCategory.LOVE, listOf("kiss", "lips", "love")),
        EmojiItem("💐", "bouquet", EmojiCategory.LOVE, listOf("flowers", "gift", "love", "romance")),

        // --- Gestures ---
        EmojiItem("👍", "thumbs up", EmojiCategory.GESTURES, listOf("like", "yes", "good", "approve", "bhalo")),
        EmojiItem("👎", "thumbs down", EmojiCategory.GESTURES, listOf("dislike", "no", "bad")),
        EmojiItem("👋", "waving hand", EmojiCategory.GESTURES, listOf("hi", "hello", "bye", "wave")),
        EmojiItem("🤚", "raised back hand", EmojiCategory.GESTURES, listOf("stop", "hand", "hi")),
        EmojiItem("👌", "ok hand", EmojiCategory.GESTURES, listOf("ok", "perfect", "nice", "good")),
        EmojiItem("✌️", "victory peace", EmojiCategory.GESTURES, listOf("peace", "two", "win")),
        EmojiItem("🤞", "crossed fingers", EmojiCategory.GESTURES, listOf("luck", "hope", "wish")),
        EmojiItem("🤟", "love you gesture", EmojiCategory.GESTURES, listOf("love", "rock", "sign")),
        EmojiItem("🤙", "call me hand", EmojiCategory.GESTURES, listOf("call", "chill", "shaka")),
        EmojiItem("👏", "clapping hands", EmojiCategory.GESTURES, listOf("clap", "bravo", "applause", "congrats")),
        EmojiItem("🙌", "raising hands", EmojiCategory.GESTURES, listOf("yay", "hooray", "praise", "celebrate")),
        EmojiItem("🤝", "handshake", EmojiCategory.GESTURES, listOf("deal", "agree", "friend")),
        EmojiItem("🙏", "folded hands", EmojiCategory.GESTURES, listOf("please", "thank", "pray", "namaste", "dhonnobad")),
        EmojiItem("💪", "flexed biceps", EmojiCategory.GESTURES, listOf("strong", "gym", "power", "workout")),
        EmojiItem("✍️", "writing hand", EmojiCategory.GESTURES, listOf("write", "note", "sign")),
        EmojiItem("👀", "eyes", EmojiCategory.GESTURES, listOf("look", "see", "watch", "curious")),
        EmojiItem("🧠", "brain", EmojiCategory.GESTURES, listOf("smart", "think", "mind")),
        EmojiItem("💃", "woman dancing", EmojiCategory.GESTURES, listOf("dance", "party", "happy")),
        EmojiItem("🕺", "man dancing", EmojiCategory.GESTURES, listOf("dance", "party", "groove")),
        EmojiItem("🧘", "meditation", EmojiCategory.GESTURES, listOf("yoga", "calm", "zen")),

        // --- Symbols ---
        EmojiItem("✨", "sparkles", EmojiCategory.SYMBOLS, listOf("magic", "shine", "glitter", "new")),
        EmojiItem("🔥", "fire", EmojiCategory.SYMBOLS, listOf("lit", "hot", "flame", "awesome")),
        EmojiItem("⭐", "star", EmojiCategory.SYMBOLS, listOf("star", "favorite", "rating")),
        EmojiItem("🌟", "glowing star", EmojiCategory.SYMBOLS, listOf("star", "bright", "amazing")),
        EmojiItem("💯", "hundred points", EmojiCategory.SYMBOLS, listOf("100", "perfect", "agree")),
        EmojiItem("💥", "collision", EmojiCategory.SYMBOLS, listOf("boom", "bang", "impact")),
        EmojiItem("✅", "check mark", EmojiCategory.SYMBOLS, listOf("yes", "done", "ok", "verified")),
        EmojiItem("❌", "cross mark", EmojiCategory.SYMBOLS, listOf("no", "wrong", "cancel")),
        EmojiItem("⚡", "high voltage", EmojiCategory.SYMBOLS, listOf("fast", "energy", "bolt", "lightning")),
        EmojiItem("❗", "exclamation mark", EmojiCategory.SYMBOLS, listOf("alert", "important", "wow")),
        EmojiItem("❓", "question mark", EmojiCategory.SYMBOLS, listOf("question", "help", "what")),
        EmojiItem("♻️", "recycling symbol", EmojiCategory.SYMBOLS, listOf("recycle", "green", "eco")),
        EmojiItem("🔔", "bell", EmojiCategory.SYMBOLS, listOf("notify", "alert", "ring")),
        EmojiItem("🎶", "musical notes", EmojiCategory.SYMBOLS, listOf("music", "melody", "song")),
        EmojiItem("💎", "gem stone", EmojiCategory.SYMBOLS, listOf("diamond", "premium", "jewel")),
        EmojiItem("🎉", "party popper", EmojiCategory.SYMBOLS, listOf("party", "congrats", "celebrate")),

        // --- Nature ---
        EmojiItem("🐶", "dog face", EmojiCategory.NATURE, listOf("dog", "puppy", "pet", "cute")),
        EmojiItem("🐱", "cat face", EmojiCategory.NATURE, listOf("cat", "kitty", "meow", "pet")),
        EmojiItem("🦁", "lion", EmojiCategory.NATURE, listOf("king", "lion", "tiger", "animal")),
        EmojiItem("🐯", "tiger", EmojiCategory.NATURE, listOf("tiger", "bengal", "bagh", "animal")),
        EmojiItem("🐼", "panda", EmojiCategory.NATURE, listOf("panda", "bear", "cute")),
        EmojiItem("🦋", "butterfly", EmojiCategory.NATURE, listOf("butterfly", "pretty", "projapoti")),
        EmojiItem("🐝", "honeybee", EmojiCategory.NATURE, listOf("bee", "honey", "buzz")),
        EmojiItem("🐢", "turtle", EmojiCategory.NATURE, listOf("slow", "turtle", "ocean")),
        EmojiItem("🐬", "dolphin", EmojiCategory.NATURE, listOf("ocean", "sea", "dolphin")),
        EmojiItem("🌸", "cherry blossom", EmojiCategory.NATURE, listOf("flower", "pink", "spring", "ful")),
        EmojiItem("🌹", "rose", EmojiCategory.NATURE, listOf("flower", "rose", "love", "golap")),
        EmojiItem("🌻", "sunflower", EmojiCategory.NATURE, listOf("flower", "sun", "yellow")),
        EmojiItem("🌺", "hibiscus", EmojiCategory.NATURE, listOf("flower", "joba", "tropical")),
        EmojiItem("🌿", "herb", EmojiCategory.NATURE, listOf("leaf", "green", "plant", "nature")),
        EmojiItem("🌴", "palm tree", EmojiCategory.NATURE, listOf("beach", "tree", "vacation")),
        EmojiItem("☀️", "sun", EmojiCategory.NATURE, listOf("sunny", "morning", "hot", "shokal")),
        EmojiItem("🌙", "crescent moon", EmojiCategory.NATURE, listOf("moon", "night", "eid", "chand")),
        EmojiItem("🌈", "rainbow", EmojiCategory.NATURE, listOf("colors", "pride", "sky")),
        EmojiItem("🌧️", "cloud with rain", EmojiCategory.NATURE, listOf("rain", "weather", "bristi")),
        EmojiItem("❄️", "snowflake", EmojiCategory.NATURE, listOf("cold", "winter", "snow")),

        // --- Food & Drink ---
        EmojiItem("☕", "hot beverage", EmojiCategory.FOOD, listOf("coffee", "tea", "cha", "morning")),
        EmojiItem("🍵", "teacup", EmojiCategory.FOOD, listOf("tea", "cha", "green tea")),
        EmojiItem("🧋", "bubble tea", EmojiCategory.FOOD, listOf("boba", "tea", "drink")),
        EmojiItem("🍕", "pizza", EmojiCategory.FOOD, listOf("pizza", "slice", "cheese", "dinner")),
        EmojiItem("🍔", "hamburger", EmojiCategory.FOOD, listOf("burger", "fastfood", "lunch")),
        EmojiItem("🍟", "french fries", EmojiCategory.FOOD, listOf("fries", "snack", "potato")),
        EmojiItem("🌮", "taco", EmojiCategory.FOOD, listOf("taco", "mexican", "food")),
        EmojiItem("🍜", "steaming bowl", EmojiCategory.FOOD, listOf("noodles", "ramen", "soup")),
        EmojiItem("🍛", "curry rice", EmojiCategory.FOOD, listOf("biryani", "curry", "rice", "bhat")),
        EmojiItem("🍗", "poultry leg", EmojiCategory.FOOD, listOf("chicken", "meat", "fried")),
        EmojiItem("🍰", "shortcake", EmojiCategory.FOOD, listOf("cake", "dessert", "sweet", "birthday")),
        EmojiItem("🎂", "birthday cake", EmojiCategory.FOOD, listOf("cake", "birthday", "party")),
        EmojiItem("🍫", "chocolate bar", EmojiCategory.FOOD, listOf("chocolate", "sweet", "candy")),
        EmojiItem("🍩", "doughnut", EmojiCategory.FOOD, listOf("donut", "sweet", "dessert")),
        EmojiItem("🍦", "soft ice cream", EmojiCategory.FOOD, listOf("icecream", "cold", "sweet")),
        EmojiItem("🍓", "strawberry", EmojiCategory.FOOD, listOf("fruit", "berry", "red")),
        EmojiItem("🥭", "mango", EmojiCategory.FOOD, listOf("mango", "aam", "fruit", "summer")),
        EmojiItem("🍉", "watermelon", EmojiCategory.FOOD, listOf("fruit", "tormuj", "summer")),
        EmojiItem("🍎", "red apple", EmojiCategory.FOOD, listOf("apple", "fruit", "healthy")),
        EmojiItem("🥤", "cup with straw", EmojiCategory.FOOD, listOf("soda", "juice", "drink")),

        // --- Activities & Sports ---
        EmojiItem("⚽", "soccer ball", EmojiCategory.ACTIVITIES, listOf("football", "soccer", "goal", "sport")),
        EmojiItem("🏏", "cricket game", EmojiCategory.ACTIVITIES, listOf("cricket", "bat", "ball", "six")),
        EmojiItem("🏀", "basketball", EmojiCategory.ACTIVITIES, listOf("basketball", "hoop", "sport")),
        EmojiItem("🎾", "tennis", EmojiCategory.ACTIVITIES, listOf("tennis", "racket", "sport")),
        EmojiItem("🎮", "video game", EmojiCategory.ACTIVITIES, listOf("game", "gaming", "controller", "play")),
        EmojiItem("🎲", "game die", EmojiCategory.ACTIVITIES, listOf("dice", "boardgame", "luck")),
        EmojiItem("🎯", "bullseye", EmojiCategory.ACTIVITIES, listOf("target", "goal", "focus")),
        EmojiItem("🏆", "trophy", EmojiCategory.ACTIVITIES, listOf("win", "champion", "award", "first")),
        EmojiItem("🥇", "first place medal", EmojiCategory.ACTIVITIES, listOf("gold", "winner", "medal")),
        EmojiItem("🎵", "musical note", EmojiCategory.ACTIVITIES, listOf("music", "song", "gaan")),
        EmojiItem("🎧", "headphone", EmojiCategory.ACTIVITIES, listOf("audio", "music", "listen")),
        EmojiItem("🎤", "microphone", EmojiCategory.ACTIVITIES, listOf("sing", "mic", "voice")),
        EmojiItem("🎬", "clapper board", EmojiCategory.ACTIVITIES, listOf("movie", "film", "cinema")),
        EmojiItem("🎨", "artist palette", EmojiCategory.ACTIVITIES, listOf("art", "paint", "design", "color")),
        EmojiItem("🎊", "confetti ball", EmojiCategory.ACTIVITIES, listOf("celebrate", "party", "happy")),
        EmojiItem("🎁", "wrapped gift", EmojiCategory.ACTIVITIES, listOf("gift", "present", "birthday")),

        // --- Travel & Places ---
        EmojiItem("✈️", "airplane", EmojiCategory.TRAVEL, listOf("flight", "travel", "trip", "plane")),
        EmojiItem("🚗", "automobile", EmojiCategory.TRAVEL, listOf("car", "drive", "road")),
        EmojiItem("🚕", "taxi", EmojiCategory.TRAVEL, listOf("cab", "uber", "taxi")),
        EmojiItem("🚌", "bus", EmojiCategory.TRAVEL, listOf("bus", "commute", "transit")),
        EmojiItem("🚆", "train", EmojiCategory.TRAVEL, listOf("rail", "metro", "train")),
        EmojiItem("🚲", "bicycle", EmojiCategory.TRAVEL, listOf("bike", "cycle", "ride")),
        EmojiItem("🏍️", "motorcycle", EmojiCategory.TRAVEL, listOf("bike", "moto", "ride")),
        EmojiItem("🚀", "rocket", EmojiCategory.TRAVEL, listOf("launch", "space", "fast", "startup")),
        EmojiItem("🏠", "house", EmojiCategory.TRAVEL, listOf("home", "bari", "ghor", "house")),
        EmojiItem("🏢", "office building", EmojiCategory.TRAVEL, listOf("office", "work", "city")),
        EmojiItem("🕌", "mosque", EmojiCategory.TRAVEL, listOf("masjid", "eid", "prayer")),
        EmojiItem("🏖️", "beach umbrella", EmojiCategory.TRAVEL, listOf("beach", "sea", "cox", "vacation")),
        EmojiItem("⛰️", "mountain", EmojiCategory.TRAVEL, listOf("hill", "nature", "hike")),
        EmojiItem("🌍", "globe europe africa", EmojiCategory.TRAVEL, listOf("earth", "world", "planet")),

        // --- Objects & Tech ---
        EmojiItem("📱", "mobile phone", EmojiCategory.OBJECTS, listOf("phone", "android", "smartphone", "call")),
        EmojiItem("💻", "laptop", EmojiCategory.OBJECTS, listOf("computer", "code", "work", "pc")),
        EmojiItem("⌨️", "keyboard", EmojiCategory.OBJECTS, listOf("type", "keyboard", "aurakey")),
        EmojiItem("📷", "camera", EmojiCategory.OBJECTS, listOf("photo", "pic", "camera")),
        EmojiItem("💡", "light bulb", EmojiCategory.OBJECTS, listOf("idea", "bright", "smart")),
        EmojiItem("🔑", "key", EmojiCategory.OBJECTS, listOf("key", "password", "lock")),
        EmojiItem("🔒", "locked", EmojiCategory.OBJECTS, listOf("privacy", "secure", "lock")),
        EmojiItem("📚", "books", EmojiCategory.OBJECTS, listOf("study", "book", "boi", "read")),
        EmojiItem("📝", "memo", EmojiCategory.OBJECTS, listOf("note", "write", "list")),
        EmojiItem("📅", "calendar", EmojiCategory.OBJECTS, listOf("date", "schedule", "event")),
        EmojiItem("⏰", "alarm clock", EmojiCategory.OBJECTS, listOf("time", "alarm", "shomoy")),
        EmojiItem("💸", "money with wings", EmojiCategory.OBJECTS, listOf("money", "taka", "cash", "pay")),
        EmojiItem("💰", "money bag", EmojiCategory.OBJECTS, listOf("rich", "taka", "dollar", "salary")),
        EmojiItem("📌", "pushpin", EmojiCategory.OBJECTS, listOf("pin", "save", "note")),

        // --- Flags ---
        EmojiItem("🇧🇩", "Bangladesh", EmojiCategory.FLAGS, listOf("bangladesh", "bd", "dhaka", "bangla")),
        EmojiItem("🇺🇸", "United States", EmojiCategory.FLAGS, listOf("usa", "us", "america", "english")),
        EmojiItem("🇬🇧", "United Kingdom", EmojiCategory.FLAGS, listOf("uk", "britain", "england", "london")),
        EmojiItem("🇸🇦", "Saudi Arabia", EmojiCategory.FLAGS, listOf("saudi", "ksa", "arabic")),
        EmojiItem("🇮🇳", "India", EmojiCategory.FLAGS, listOf("india", "in", "hindi")),
        EmojiItem("🇵🇰", "Pakistan", EmojiCategory.FLAGS, listOf("pakistan", "pk", "urdu")),
        EmojiItem("🇪🇸", "Spain", EmojiCategory.FLAGS, listOf("spain", "es", "spanish")),
        EmojiItem("🇫🇷", "France", EmojiCategory.FLAGS, listOf("france", "fr", "french", "paris")),
        EmojiItem("🇩🇪", "Germany", EmojiCategory.FLAGS, listOf("germany", "de", "german")),
        EmojiItem("🇷🇺", "Russia", EmojiCategory.FLAGS, listOf("russia", "ru", "russian")),
        EmojiItem("🇯🇵", "Japan", EmojiCategory.FLAGS, listOf("japan", "jp", "japanese", "tokyo")),
        EmojiItem("🇰🇷", "South Korea", EmojiCategory.FLAGS, listOf("korea", "kr", "korean", "seoul")),
        EmojiItem("🇵🇹", "Portugal", EmojiCategory.FLAGS, listOf("portugal", "pt", "portuguese")),
        EmojiItem("🇧🇷", "Brazil", EmojiCategory.FLAGS, listOf("brazil", "br", "portuguese")),
        EmojiItem("🇮🇹", "Italy", EmojiCategory.FLAGS, listOf("italy", "it", "italian")),
        EmojiItem("🇹🇷", "Turkey", EmojiCategory.FLAGS, listOf("turkey", "tr", "turkish"))
    )

    private val byCategoryMap: Map<EmojiCategory, List<EmojiItem>> =
        allEmojis.groupBy { it.category }

    fun emojisForCategory(category: EmojiCategory, recentEmojis: List<String>): List<EmojiItem> {
        return if (category == EmojiCategory.RECENT) {
            val lookup = allEmojis.associateBy { it.emoji }
            recentEmojis.map { emojiStr ->
                lookup[emojiStr] ?: EmojiItem(
                    emoji = emojiStr,
                    name = "recent emoji",
                    category = EmojiCategory.RECENT,
                    keywords = emptyList()
                )
            }
        } else {
            byCategoryMap[category].orEmpty()
        }
    }

    fun search(query: String): List<EmojiItem> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return allEmojis
        return allEmojis.filter { item ->
            item.emoji == q ||
                item.name.lowercase().contains(q) ||
                item.category.title.lowercase().contains(q) ||
                item.keywords.any { it.lowercase().contains(q) }
        }
    }
}
