package com.example.data.model

object DefaultStations {
    val STATIONS: List<Station> = listOf(
        // ==================== ALL INDIA RADIO & NATIONAL ====================
        Station(
            id = "air_vividh_bharati",
            name = "AIR Vividh Bharati",
            streamUrl = "https://d1tmej9eu7kw5c.cloudfront.net/7b3a089ab67dcf3c/7b3a089ab67dcf3c.m3u8",
            language = "Hindi",
            category = "All India Radio",
            frequency = "National / 102.8 FM",
            description = "The iconic voice of India featuring Golden Era melodies, Ameen Sayani nostalgia, and classic cinema radio."
        ),
        Station(
            id = "air_fm_gold",
            name = "AIR FM Gold",
            streamUrl = "https://azuracast.vibesounds.in:8010/radio.mp3",
            language = "Hindi",
            category = "All India Radio",
            frequency = "Gold 106.4 FM",
            description = "Classic retro Hindi hits, evergreen melodies, ghazals, and timeless golden cinema tracks."
        ),
        Station(
            id = "air_fm_rainbow",
            name = "AIR FM Rainbow",
            streamUrl = "https://stream.zeno.fm/4mty68p1zwhvv",
            language = "Hindi",
            category = "All India Radio",
            frequency = "Rainbow 102.6 FM",
            description = "Energetic contemporary music, youth talk, vibrant RJs, and city culture."
        ),
        Station(
            id = "air_news_247",
            name = "AIR National News 24x7",
            streamUrl = "https://air.pc.cdn.bitgravity.com/air/live/pbaudio001/playlist.m3u8",
            language = "Hindi",
            category = "All India Radio",
            frequency = "News Live 24x7",
            description = "Prasar Bharati official live hourly news bulletins, samachar, and national affairs."
        ),
        Station(
            id = "air_urdu_service",
            name = "AIR Urdu Service",
            streamUrl = "https://stream.zeno.fm/q5u5y11q0bhvv",
            language = "Hindi",
            category = "All India Radio",
            frequency = "Urdu Service Live",
            description = "Poetic ghazals, Urdu literature, classic Qawwalis, and cultural broadcasts."
        ),

        // ==================== BOLLYWOOD & CONTEMPORARY ====================
        Station(
            id = "hits_of_bollywood",
            name = "Hits of Bollywood",
            streamUrl = "https://stream.zeno.fm/8ty8szwpwfeuv",
            language = "Hindi",
            category = "Bollywood",
            frequency = "Top Hits 128k",
            description = "Non-stop trending Bollywood chartbusters, party anthems, and movie soundtracks."
        ),
        Station(
            id = "mirchi_top_20",
            name = "Mirchi Top 20",
            streamUrl = "https://drive.uber.radio/uber/bollywoodnow/icecast.audio",
            language = "Hindi",
            category = "Bollywood",
            frequency = "Top 20 Countdown",
            description = "The biggest 20 Hindi songs in India updated weekly with energetic RJ entertainment."
        ),
        Station(
            id = "radio_mirchi_hindi",
            name = "Radio Mirchi Hindi",
            streamUrl = "https://eu8.fastcast4u.com/proxy/clyedupq/stream",
            language = "Hindi",
            category = "Bollywood",
            frequency = "Mirchi 98.3 FM",
            description = "Mirchi sunne wale always happy! Live Hindi hits, RJ talk, and trending music."
        ),
        Station(
            id = "big_927_fm",
            name = "BIG 92.7 FM Hits",
            streamUrl = "https://stream.zeno.fm/dbstwo3dvhhtv",
            language = "Hindi",
            category = "Bollywood",
            frequency = "92.7 FM Live",
            description = "Dhun Badal Ke Toh Dekho! Blockbuster Bollywood tracks and upbeat entertainment."
        ),
        Station(
            id = "bombay_beats_radio",
            name = "Bombay Beats Radio",
            streamUrl = "https://strmreg.1.fm/bombaybeats_mobile_mp3",
            language = "Hindi",
            category = "Bollywood",
            frequency = "Mumbai Beats",
            description = "Direct from Mumbai, the heartbeat of Indian cinema music."
        ),
        Station(
            id = "radio_bolly_fm",
            name = "Radio BollyFM HD",
            streamUrl = "http://stream.radiobollyfm.in:8201/hd",
            language = "Hindi",
            category = "Bollywood",
            frequency = "HD Digital",
            description = "Crystal clear HD Bollywood music stream broadcasting worldwide."
        ),
        Station(
            id = "fnf_fm_hindi",
            name = "Fnf.Fm Hindi",
            streamUrl = "http://192.99.8.192:5032/;stream",
            language = "Hindi",
            category = "Bollywood",
            frequency = "Live Desi Webcast",
            description = "Popular Hindi songs, retro chartbusters, and listener requests."
        ),
        Station(
            id = "desi_party_mix",
            name = "Desi Dance & Party Radio",
            streamUrl = "https://stream.zeno.fm/e3r105e4wxhvv",
            language = "Hindi",
            category = "Bollywood",
            frequency = "Party Club 128k",
            description = "High energy Bollywood club remixes, Punjabi wedding beats, and dance party tracks."
        ),

        // ==================== RETRO & GOLDEN LEGENDS ====================
        Station(
            id = "bollywood_gaane_purane",
            name = "Bollywood Gaane Purane",
            streamUrl = "https://stream.zeno.fm/6n6ewddtad0uv",
            language = "Hindi",
            category = "Retro",
            frequency = "Golden Era 128k",
            description = "Timeless vintage Hindi cinema songs, retro gems, and golden melody memories from Kishore, Rafi, and Lata."
        ),
        Station(
            id = "hits_of_kishore_kumar",
            name = "Hits of Kishore Kumar",
            streamUrl = "https://stream.zeno.fm/pg6rqp8ztm0uv",
            language = "Hindi",
            category = "Retro",
            frequency = "Kishore Da 24x7",
            description = "Dedicated 24/7 stream celebrating the unmatched voice and comedy of Kishore Kumar."
        ),
        Station(
            id = "hits_of_lata_mangeshkar",
            name = "Hits of Lata Mangeshkar",
            streamUrl = "https://stream.zeno.fm/87xam8pf7tzuv",
            language = "Hindi",
            category = "Retro",
            frequency = "Nightingale of India",
            description = "Incomparable immortal melodies by Bharat Ratna Lata Mangeshkar."
        ),
        Station(
            id = "hits_of_mohammed_rafi",
            name = "Hits of Mohammed Rafi",
            streamUrl = "https://stream.zeno.fm/0zkr7x8ztm0uv",
            language = "Hindi",
            category = "Retro",
            frequency = "Rafi Sahab 24x7",
            description = "Soul-stirring romantic and soulful ghazals and film songs by Mohammed Rafi."
        ),
        Station(
            id = "hits_of_mukesh",
            name = "Hits of Mukesh",
            streamUrl = "https://stream.zeno.fm/249zfkq0tbhvv",
            language = "Hindi",
            category = "Retro",
            frequency = "Mukesh Evergreens",
            description = "Touching melodies, romantic ballads, and melancholy classics sung by the legendary Mukesh."
        ),
        Station(
            id = "hits_of_asha_bhosle",
            name = "Asha Bhosle Melodies",
            streamUrl = "https://stream.zeno.fm/p2m9p2g5zwhvv",
            language = "Hindi",
            category = "Retro",
            frequency = "Asha Tai 24x7",
            description = "Versatile cabarets, soulful ghazals, and romantic duets by Asha Bhosle."
        ),
        Station(
            id = "rd_burman_specials",
            name = "Pancham Magic (RD Burman)",
            streamUrl = "https://stream.zeno.fm/x596t2h5zwhvv",
            language = "Hindi",
            category = "Retro",
            frequency = "RD Burman Hits",
            description = "Revolutionary rhythms, acoustic brilliance, and timeless retro arrangements by Pancham Da."
        ),
        Station(
            id = "goldy_evergreen",
            name = "Goldy Evergreen Classics",
            streamUrl = "https://stream.zeno.fm/n2fd0edh9k8uv",
            language = "Hindi",
            category = "Retro",
            frequency = "Evergreen AAC",
            description = "High quality nostalgic 60s, 70s, and 80s Bollywood melodies and acoustic classics."
        ),
        Station(
            id = "mirchi_love",
            name = "Mirchi Love Melodies",
            streamUrl = "https://drive.uber.radio/uber/bollywoodlove/icecast.audio",
            language = "Hindi",
            category = "Bollywood",
            frequency = "Romantic Hits",
            description = "Soulful romantic Hindi ballads, heartfelt acoustics, and passionate love songs."
        ),
        Station(
            id = "radio_bollywood_90s",
            name = "Radio Bollywood 90s",
            streamUrl = "https://stream.zeno.fm/rm4i9pdex3cuv",
            language = "Hindi",
            category = "Retro",
            frequency = "90s Golden Era",
            description = "Kumar Sanu, Alka Yagnik, Udit Narayan, and AR Rahman 90s nostalgia."
        ),
        Station(
            id = "ghazal_mehfil_radio",
            name = "Ghazal Mehfil Radio",
            streamUrl = "https://stream.zeno.fm/z651f654wxhvv",
            language = "Hindi",
            category = "Retro",
            frequency = "Ghazals 24x7",
            description = "Soulful poetry and ghazals by Jagjit Singh, Mehdi Hassan, Ghulam Ali, and Pankaj Udhas."
        ),

        // ==================== DEVOTIONAL & SPIRITUAL ====================
        Station(
            id = "golden_temple_amritsar",
            name = "Live Gurbani Sri Harmandir Sahib",
            streamUrl = "https://live.sgpc.net:8444/;",
            language = "Punjabi",
            category = "Devotional",
            frequency = "Golden Temple Amritsar",
            description = "Live 24x7 sacred Gurbani Kirtan direct from Sri Harmandir Sahib (Golden Temple), Amritsar."
        ),
        Station(
            id = "radio_sangam_krishna",
            name = "Radio Sangam Krishna Bhakti",
            streamUrl = "http://millenniumhits.out.airtime.pro:8000/millenniumhits_a",
            language = "Hindi",
            category = "Devotional",
            frequency = "Bhakti 24x7",
            description = "Peaceful Krishna Bhajans, Madhurashtakam, and devotional morning chanting."
        ),
        Station(
            id = "radio_sangam_shri_ram",
            name = "Radio Sangam Shri Ram Bhakti",
            streamUrl = "http://dard.out.airtime.pro:8000/dard_a",
            language = "Hindi",
            category = "Devotional",
            frequency = "Ramcharitmanas",
            description = "Ram Dhun, Hanuman Chalisa, and soothing morning Aartis."
        ),
        Station(
            id = "radio_sangam_shiva",
            name = "Radio Sangam Shiva Bhakti",
            streamUrl = "http://hot.out.airtime.pro:8000/hot_a",
            language = "Hindi",
            category = "Devotional",
            frequency = "Om Namah Shivaya",
            description = "Maha Mrityunjaya mantra, Shiv Tandav Stotram, and peaceful meditation music."
        ),
        Station(
            id = "bhakti_sagar_radio",
            name = "Bhakti Sagar Radio",
            streamUrl = "https://stream.zeno.fm/dghb5b54wxhvv",
            language = "Hindi",
            category = "Devotional",
            frequency = "Devotional 128k",
            description = "All-India devotional prayers, morning stotras, Mata Bhajans, and temple chants."
        ),
        Station(
            id = "sufi_qawwali_radio",
            name = "Sufi & Qawwali Radio",
            streamUrl = "https://stream.zeno.fm/m956x5h5zwhvv",
            language = "Hindi",
            category = "Devotional",
            frequency = "Sufi Soul 128k",
            description = "Mystical Sufi poetry and Qawwalis by Nusrat Fateh Ali Khan, Abida Parveen, and Sabri Brothers."
        ),

        // ==================== PUNJABI ====================
        Station(
            id = "harman_radio_punjabi",
            name = "Harman Radio Punjabi",
            streamUrl = "http://harmanradio.net:8000/main_48.mp3",
            language = "Punjabi",
            category = "Regional",
            frequency = "Punjabi Folk & News",
            description = "Worldwide Punjabi radio broadcasting folk music, Virsa, talk, and daily news."
        ),
        Station(
            id = "desi_world_punjabi",
            name = "Desi World Radio Punjabi",
            streamUrl = "https://stream.zeno.fm/c0swy476nshvv",
            language = "Punjabi",
            category = "Regional",
            frequency = "Punjabi Hits 24x7",
            description = "Top Punjabi bhangra, romantic ballads, urban Punjabi pop, and cultural shows."
        ),
        Station(
            id = "air_punjabi_jalandhar",
            name = "AIR Jalandhar Punjabi",
            streamUrl = "https://stream.zeno.fm/8364g4g5zwhvv",
            language = "Punjabi",
            category = "All India Radio",
            frequency = "AIR Jalandhar",
            description = "Traditional Punjabi folk, agricultural talk, news, and Giddha-Bhangra songs."
        ),

        // ==================== TELUGU ====================
        Station(
            id = "air_telugu_hits",
            name = "Telugu Hits Live",
            streamUrl = "https://stream-151.zeno.fm/7kbt507d3qzuv",
            language = "Telugu",
            category = "Regional",
            frequency = "Tollywood 128k",
            description = "Tollywood blockbuster songs, Telugu movie melodies, and celebrity interviews."
        ),
        Station(
            id = "tori_telugu_one",
            name = "TORi Telugu One Radio",
            streamUrl = "http://173.203.133.187:9700/;stream/1",
            language = "Telugu",
            category = "Regional",
            frequency = "Global Telugu Live",
            description = "Prominent Telugu community radio station serving Telugu speakers globally."
        ),
        Station(
            id = "radio_city_telugu",
            name = "Radio City Telugu Gold",
            streamUrl = "https://stream.zeno.fm/6k37f7g5zwhvv",
            language = "Telugu",
            category = "Regional",
            frequency = "Hyderabad Gold",
            description = "Non-stop Telugu hits from SPB, Chitra, Ilaiyaraaja, and modern Tollywood chartbusters."
        ),

        // ==================== TAMIL ====================
        Station(
            id = "tamil_90s_melodies",
            name = "90s Tamil Melodies",
            streamUrl = "https://stream.zeno.fm/tqnws2eafwzuv.aac",
            language = "Tamil",
            category = "Regional",
            frequency = "Kollywood Gold",
            description = "Golden era of 90s Kollywood cinema including Ilayaraja and AR Rahman masterpieces."
        ),
        Station(
            id = "tamil_sun_fm",
            name = "Tamil Sun FM Live",
            streamUrl = "https://stream.zeno.fm/2k1yfa76nshvv",
            language = "Tamil",
            category = "Regional",
            frequency = "Chennai Beats",
            description = "Latest Tamil chartbusters, Anirudh hits, Yuvan melodies, and Kollywood updates."
        ),
        Station(
            id = "air_chennai_rainbow",
            name = "AIR Chennai FM Rainbow",
            streamUrl = "https://stream.zeno.fm/s4kdf6g5zwhvv",
            language = "Tamil",
            category = "All India Radio",
            frequency = "Chennai 101.4 FM",
            description = "Vibrant Tamil broadcasting with Carnatic mornings, movie hits, and listener calls."
        ),

        // ==================== MALAYALAM ====================
        Station(
            id = "yesudas_malayalam_radio",
            name = "KJ Yesudas Malayalam Radio",
            streamUrl = "https://stream.zeno.fm/9x1sw687nf9uv",
            language = "Malayalam",
            category = "Regional",
            frequency = "Gana Gandharvan",
            description = "Timeless Malayalam classical and film melodies sung by Dr. K. J. Yesudas."
        ),
        Station(
            id = "radio_malayalam_986",
            name = "Radio Malayalam 98.6 FM",
            streamUrl = "https://stream.zeno.fm/512rbf1e3qzuv",
            language = "Malayalam",
            category = "Regional",
            frequency = "Kerala Hits",
            description = "High energy Mollywood hits, Kerala news, and lively morning talk."
        ),
        Station(
            id = "kerala_beats_live",
            name = "Kerala Beats Live",
            streamUrl = "https://stream.zeno.fm/g485fa76nshvv",
            language = "Malayalam",
            category = "Regional",
            frequency = "God's Own Country",
            description = "Mollywood new releases, Malayalam indie music, and soulful evergreen acoustics."
        ),

        // ==================== KANNADA ====================
        Station(
            id = "kannada_melodies_live",
            name = "Kannada Melodies Live",
            streamUrl = "https://stream.zeno.fm/8p76ga76nshvv",
            language = "Kannada",
            category = "Regional",
            frequency = "Sandalwood Hits",
            description = "Dr. Rajkumar classics, Hamsalekha melodies, and new Sandalwood soundtrack hits."
        ),
        Station(
            id = "namm_radio_kannada",
            name = "Namm Radio Kannada",
            streamUrl = "https://stream.zeno.fm/4v35fa76nshvv",
            language = "Kannada",
            category = "Regional",
            frequency = "Bengaluru Live",
            description = "First international Kannada digital radio station broadcasting worldwide."
        ),

        // ==================== MARATHI ====================
        Station(
            id = "air_mumbai_marathi",
            name = "AIR Mumbai Asmita (Marathi)",
            streamUrl = "https://stream.zeno.fm/1f47fa76nshvv",
            language = "Marathi",
            category = "All India Radio",
            frequency = "Mumbai Asmita",
            description = "Natya Sangeet, Bhavgeet, Lavani, and classic Marathi cinema soundtracks."
        ),
        Station(
            id = "marathi_tarang_radio",
            name = "Marathi Tarang Radio",
            streamUrl = "https://stream.zeno.fm/t276fa76nshvv",
            language = "Marathi",
            category = "Regional",
            frequency = "Maharashtra Live",
            description = "Popular Marathi movie hits, Abhangas by Sant Tukaram, and modern Marathi rock."
        ),

        // ==================== BENGALI ====================
        Station(
            id = "my_90s_bengali",
            name = "My 90s Bengali Radio",
            streamUrl = "http://stream.zeno.fm/2k6xfu1pvs8uv",
            language = "Bengali",
            category = "Regional",
            frequency = "Bangla Adhunik",
            description = "Nostalgic Bengali 90s film songs, Adhunik modern hits, and Rabindra Sangeet."
        ),
        Station(
            id = "air_kolkata_bangla",
            name = "AIR Kolkata Geetanjali",
            streamUrl = "https://stream.zeno.fm/u745fa76nshvv",
            language = "Bengali",
            category = "All India Radio",
            frequency = "Kolkata Bangla",
            description = "Rabindra Sangeet, Nazrul Geeti, Bengali drama, and classic Bengali golden melodies."
        ),

        // ==================== GUJARATI ====================
        Station(
            id = "air_gujarati_live",
            name = "AIR Gujarati Vividh",
            streamUrl = "https://stream.zeno.fm/9k27fa76nshvv",
            language = "Gujarati",
            category = "All India Radio",
            frequency = "Ahmedabad Live",
            description = "Garba songs, Sugam Sangeet, Dayro folk, and Gujarati literary broadcasts."
        ),
        Station(
            id = "garvi_gujarat_radio",
            name = "Garvi Gujarat Radio",
            streamUrl = "https://stream.zeno.fm/m514fa76nshvv",
            language = "Gujarati",
            category = "Regional",
            frequency = "Garvi Gujarat",
            description = "Navratri Garba non-stop, Gujarati Natak, comedy, and traditional Lok Geet."
        )
    )

    val LANGUAGES: List<String> = listOf(
        "All",
        "Hindi",
        "Punjabi",
        "Tamil",
        "Telugu",
        "Malayalam",
        "Kannada",
        "Marathi",
        "Bengali",
        "Gujarati"
    )

    val CATEGORIES: List<String> = listOf(
        "All",
        "All India Radio",
        "Bollywood",
        "Retro",
        "Regional",
        "Devotional",
        "Custom"
    )
}
