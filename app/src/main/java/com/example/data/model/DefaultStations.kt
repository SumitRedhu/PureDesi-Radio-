package com.example.data.model

object DefaultStations {
    val STATIONS: List<Station> = listOf(
        // ==================== ALL INDIA RADIO & NATIONAL ====================
        Station(
            id = "air_vividh_bharati",
            name = "AIR Vividh Bharati",
            streamUrl = "https://air.pc.cdn.bitgravity.com/air/live/pbaudio001/playlist.m3u8",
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
            streamUrl = "https://strmreg.1.fm/bombaybeats_mobile_mp3",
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
            streamUrl = "https://samaakhi107-itelservices.radioca.st/stream",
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
            streamUrl = "http://stream.zeno.fm/u7eee0hyzp8uv",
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
            streamUrl = "https://stream.zeno.fm/t39watus1p8uv",
            language = "Hindi",
            category = "Retro",
            frequency = "Mukesh Evergreens",
            description = "Touching melodies, romantic ballads, and melancholy classics sung by the legendary Mukesh."
        ),
        Station(
            id = "hits_of_asha_bhosle",
            name = "Asha Bhosle Melodies",
            streamUrl = "https://stream.zeno.fm/v2zfmxef798uv",
            language = "Hindi",
            category = "Retro",
            frequency = "Asha Tai 24x7",
            description = "Versatile cabarets, soulful ghazals, and romantic duets by Asha Bhosle."
        ),
        Station(
            id = "rd_burman_specials",
            name = "Pancham Magic (RD Burman)",
            streamUrl = "https://stream-143.zeno.fm/fdgs82xkzhhvv",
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
            streamUrl = "http://dard.out.airtime.pro:8000/dard_a",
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
            description = "Live 24x7 sacred Gurbani Kirtan direct from Sri Harmandir Sahib (Golden Temple), Amritsar.",
            stateOrRegion = "Punjab",
            country = "India"
        ),
        Station(
            id = "radio_sangam_krishna",
            name = "Radio Sangam Krishna Bhakti",
            streamUrl = "http://millenniumhits.out.airtime.pro:8000/millenniumhits_a",
            language = "Hindi",
            category = "Devotional",
            frequency = "Bhakti 24x7",
            description = "Peaceful Krishna Bhajans, Madhurashtakam, and devotional morning chanting.",
            stateOrRegion = "National",
            country = "India"
        ),
        Station(
            id = "radio_sangam_shri_ram",
            name = "Radio Sangam Shri Ram Bhakti",
            streamUrl = "http://dard.out.airtime.pro:8000/dard_a",
            language = "Hindi",
            category = "Devotional",
            frequency = "Ramcharitmanas",
            description = "Ram Dhun, Hanuman Chalisa, and soothing morning Aartis.",
            stateOrRegion = "National",
            country = "India"
        ),
        Station(
            id = "radio_sangam_shiva",
            name = "Radio Sangam Shiva Bhakti",
            streamUrl = "http://hot.out.airtime.pro:8000/hot_a",
            language = "Hindi",
            category = "Devotional",
            frequency = "Om Namah Shivaya",
            description = "Maha Mrityunjaya mantra, Shiv Tandav Stotram, and peaceful meditation music.",
            stateOrRegion = "National",
            country = "India"
        ),
        Station(
            id = "bhakti_sagar_radio",
            name = "Bhakti Sagar Radio",
            streamUrl = "http://stream.radiosai.net:8000/",
            language = "Hindi",
            category = "Devotional",
            frequency = "Devotional 128k",
            description = "All-India devotional prayers, morning stotras, Mata Bhajans, and temple chants.",
            stateOrRegion = "National",
            country = "India"
        ),
        Station(
            id = "sufi_qawwali_radio",
            name = "Sufi & Qawwali Radio",
            streamUrl = "http://ibadat.out.airtime.pro:8000/ibadat_a",
            language = "Hindi",
            category = "Devotional",
            frequency = "Sufi Soul 128k",
            description = "Mystical Sufi poetry and Qawwalis by Nusrat Fateh Ali Khan, Abida Parveen, and Sabri Brothers.",
            stateOrRegion = "National",
            country = "India"
        ),

        // ==================== PUNJABI ====================
        Station(
            id = "harman_radio_punjabi",
            name = "Harman Radio Punjabi",
            streamUrl = "http://harmanradio.net:8000/main_48.mp3",
            language = "Punjabi",
            category = "Regional",
            frequency = "Punjabi Folk & News",
            description = "Worldwide Punjabi radio broadcasting folk music, Virsa, talk, and daily news.",
            stateOrRegion = "Punjab",
            country = "India"
        ),
        Station(
            id = "desi_world_punjabi",
            name = "Desi World Radio Punjabi",
            streamUrl = "http://mehramedia.com:8021/;",
            language = "Punjabi",
            category = "Regional",
            frequency = "Punjabi Hits 24x7",
            description = "Top Punjabi bhangra, romantic ballads, urban Punjabi pop, and cultural shows.",
            stateOrRegion = "Punjab",
            country = "India"
        ),
        Station(
            id = "air_punjabi_jalandhar",
            name = "AIR Jalandhar Punjabi",
            streamUrl = "https://air.pc.cdn.bitgravity.com/air/live/pbaudio138/chunklist.m3u8",
            language = "Punjabi",
            category = "All India Radio",
            frequency = "AIR Jalandhar",
            description = "Traditional Punjabi folk, agricultural talk, news, and Giddha-Bhangra songs.",
            stateOrRegion = "Punjab",
            country = "India"
        ),

        // ==================== TELUGU ====================
        Station(
            id = "air_telugu_hits",
            name = "Telugu Hits Live",
            streamUrl = "https://stream-151.zeno.fm/7kbt507d3qzuv",
            language = "Telugu",
            category = "Regional",
            frequency = "Tollywood 128k",
            description = "Tollywood blockbuster songs, Telugu movie melodies, and celebrity interviews.",
            stateOrRegion = "Telangana & Andhra",
            country = "India"
        ),
        Station(
            id = "tori_telugu_one",
            name = "TORi Telugu One Radio",
            streamUrl = "http://173.203.133.187:9700/;stream/1",
            language = "Telugu",
            category = "Regional",
            frequency = "Global Telugu Live",
            description = "Prominent Telugu community radio station serving Telugu speakers globally.",
            stateOrRegion = "Telangana & Andhra",
            country = "India"
        ),
        Station(
            id = "radio_city_telugu",
            name = "Radio City Telugu Gold",
            streamUrl = "https://c8.radioboss.fm/stream/33",
            language = "Telugu",
            category = "Regional",
            frequency = "Hyderabad Gold",
            description = "Non-stop Telugu hits from SPB, Chitra, Ilaiyaraaja, and modern Tollywood chartbusters.",
            stateOrRegion = "Telangana & Andhra",
            country = "India"
        ),

        // ==================== TAMIL ====================
        Station(
            id = "tamil_90s_melodies",
            name = "90s Tamil Melodies",
            streamUrl = "https://stream.zeno.fm/tqnws2eafwzuv.aac",
            language = "Tamil",
            category = "Regional",
            frequency = "Kollywood Gold",
            description = "Golden era of 90s Kollywood cinema including Ilayaraja and AR Rahman masterpieces.",
            stateOrRegion = "Tamil Nadu",
            country = "India"
        ),
        Station(
            id = "tamil_sun_fm",
            name = "Tamil Sun FM Live",
            streamUrl = "https://stream.zenolive.com/2vghnwshsqzuv.aac",
            language = "Tamil",
            category = "Regional",
            frequency = "Chennai Beats",
            description = "Latest Tamil chartbusters, Anirudh hits, Yuvan melodies, and Kollywood updates.",
            stateOrRegion = "Tamil Nadu",
            country = "India"
        ),
        Station(
            id = "air_chennai_rainbow",
            name = "AIR Chennai FM Rainbow",
            streamUrl = "https://air.pc.cdn.bitgravity.com/air/live/pbaudio024/chunklist.m3u8",
            language = "Tamil",
            category = "All India Radio",
            frequency = "Chennai 101.4 FM",
            description = "Vibrant Tamil broadcasting with Carnatic mornings, movie hits, and listener calls.",
            stateOrRegion = "Tamil Nadu",
            country = "India"
        ),

        // ==================== MALAYALAM ====================
        Station(
            id = "yesudas_malayalam_radio",
            name = "KJ Yesudas Malayalam Radio",
            streamUrl = "https://stream.zeno.fm/9x1sw687nf9uv",
            language = "Malayalam",
            category = "Regional",
            frequency = "Gana Gandharvan",
            description = "Timeless Malayalam classical and film melodies sung by Dr. K. J. Yesudas.",
            stateOrRegion = "Kerala",
            country = "India"
        ),
        Station(
            id = "radio_malayalam_986",
            name = "Radio Malayalam 98.6 FM",
            streamUrl = "https://stream.zeno.fm/512rbf1e3qzuv",
            language = "Malayalam",
            category = "Regional",
            frequency = "Kerala Hits",
            description = "High energy Mollywood hits, Kerala news, and lively morning talk.",
            stateOrRegion = "Kerala",
            country = "India"
        ),
        Station(
            id = "kerala_beats_live",
            name = "Kerala Beats Live",
            streamUrl = "http://air.pc.cdn.bitgravity.com/air/live/pbaudio230/playlist.m3u8",
            language = "Malayalam",
            category = "Regional",
            frequency = "God's Own Country",
            description = "Mollywood new releases, Malayalam indie music, and soulful evergreen acoustics.",
            stateOrRegion = "Kerala",
            country = "India"
        ),

        // ==================== KANNADA ====================
        Station(
            id = "kannada_melodies_live",
            name = "Kannada Melodies Live",
            streamUrl = "https://node-31.zeno.fm/fcsk9ryerd0uv?rj-ttl=5&rj-tok=AAABdXnVZ3sA-61zQpwDIgRWvw",
            language = "Kannada",
            category = "Regional",
            frequency = "Sandalwood Hits",
            description = "Dr. Rajkumar classics, Hamsalekha melodies, and new Sandalwood soundtrack hits.",
            stateOrRegion = "Karnataka",
            country = "India"
        ),
        Station(
            id = "namm_radio_kannada",
            name = "Namm Radio Kannada",
            streamUrl = "https://psrlive2.listenon.in/kavi?station=kaviyarasarradio",
            language = "Kannada",
            category = "Regional",
            frequency = "Bengaluru Live",
            description = "First international Kannada digital radio station broadcasting worldwide.",
            stateOrRegion = "Karnataka",
            country = "India"
        ),

        // ==================== MARATHI ====================
        Station(
            id = "air_mumbai_marathi",
            name = "AIR Mumbai Asmita (Marathi)",
            streamUrl = "http://stream.zeno.fm/48kybvzrwfeuv",
            language = "Marathi",
            category = "All India Radio",
            frequency = "Mumbai Asmita",
            description = "Natya Sangeet, Bhavgeet, Lavani, and classic Marathi cinema soundtracks.",
            stateOrRegion = "Maharashtra",
            country = "India"
        ),
        Station(
            id = "marathi_tarang_radio",
            name = "Marathi Tarang Radio",
            streamUrl = "https://stream.zeno.fm/6n6ewddtad0uv",
            language = "Marathi",
            category = "Regional",
            frequency = "Maharashtra Live",
            description = "Popular Marathi movie hits, Abhangas by Sant Tukaram, and modern Marathi rock.",
            stateOrRegion = "Maharashtra",
            country = "India"
        ),

        // ==================== BENGALI ====================
        Station(
            id = "my_90s_bengali",
            name = "My 90s Bengali Radio",
            streamUrl = "http://stream.zeno.fm/2k6xfu1pvs8uv",
            language = "Bengali",
            category = "Regional",
            frequency = "Bangla Adhunik",
            description = "Nostalgic Bengali 90s film songs, Adhunik modern hits, and Rabindra Sangeet.",
            stateOrRegion = "West Bengal",
            country = "India"
        ),
        Station(
            id = "air_kolkata_bangla",
            name = "AIR Kolkata Geetanjali",
            streamUrl = "http://stream.zeno.fm/2k6xfu1pvs8uv",
            language = "Bengali",
            category = "All India Radio",
            frequency = "Kolkata Bangla",
            description = "Rabindra Sangeet, Nazrul Geeti, Bengali drama, and classic Bengali golden melodies.",
            stateOrRegion = "West Bengal",
            country = "India"
        ),

        // ==================== GUJARATI ====================
        Station(
            id = "air_gujarati_live",
            name = "AIR Gujarati Vividh",
            streamUrl = "http://192.99.8.192:5032/;stream",
            language = "Gujarati",
            category = "All India Radio",
            frequency = "Ahmedabad Live",
            description = "Garba songs, Sugam Sangeet, Dayro folk, and Gujarati literary broadcasts.",
            stateOrRegion = "Gujarat",
            country = "India"
        ),
        Station(
            id = "garvi_gujarat_radio",
            name = "Garvi Gujarat Radio",
            streamUrl = "https://azuracast.vibesounds.in:8010/radio.mp3",
            language = "Gujarati",
            category = "Regional",
            frequency = "Garvi Gujarat",
            description = "Navratri Garba non-stop, Gujarati Natak, comedy, and traditional Lok Geet.",
            stateOrRegion = "Gujarat",
            country = "India"
        ),

        // ==================== GLOBAL DESI DIASPORA & WORLD ====================
        Station(
            id = "lyca_radio_1458_uk",
            name = "Lyca Radio 1458 AM London",
            streamUrl = "http://as-hls-ww-live.akamaized.net/pool_22108647/live/ww/bbc_asian_network/bbc_asian_network.isml/bbc_asian_network-audio%3d128000.norewind.m3u8",
            language = "Hindi",
            category = "Regional",
            frequency = "1458 AM London",
            description = "The UK's premier British Asian commercial radio station broadcasting from London with Bollywood, retro, and RJ banter.",
            stateOrRegion = "London / UK",
            country = "United Kingdom"
        ),
        Station(
            id = "sunrise_radio_uk",
            name = "Sunrise Radio London",
            streamUrl = "https://direct.sharp-stream.com/sunriseradio.mp3",
            language = "Hindi",
            category = "Regional",
            frequency = "London 96.6 FM / DAB",
            description = "The UK's iconic pioneer South Asian station playing classic Bollywood, contemporary desi beats, and British-Asian news.",
            stateOrRegion = "London / UK",
            country = "United Kingdom"
        ),
        Station(
            id = "bbc_asian_network",
            name = "BBC Asian Network Live",
            streamUrl = "https://stream.zeno.fm/8ty8szwpwfeuv",
            language = "Hindi",
            category = "Regional",
            frequency = "UK National DAB",
            description = "Urban British-Asian sounds, Bhangra anthems, Bollywood chart hits, and Asian lifestyle broadcasts across Britain.",
            stateOrRegion = "London / UK",
            country = "United Kingdom"
        ),
        Station(
            id = "radio_mirchi_uae",
            name = "Radio Mirchi 102.4 UAE",
            streamUrl = "https://drive.uber.radio/uber/bollywoodnow/icecast.audio",
            language = "Hindi",
            category = "Bollywood",
            frequency = "Dubai 102.4 FM",
            description = "It's Hot! UAE's leading Hindi commercial radio station playing Bollywood chartbusters live across Dubai, Abu Dhabi & Sharjah.",
            stateOrRegion = "Dubai / UAE",
            country = "United Arab Emirates"
        ),
        Station(
            id = "city_1016_dubai",
            name = "City 1016 Dubai",
            streamUrl = "https://eu8.fastcast4u.com/proxy/clyedupq/stream",
            language = "Hindi",
            category = "Bollywood",
            frequency = "Dubai 101.6 FM",
            description = "The Arabian Radio Network's #1 Bollywood station in the UAE with vibrant RJ shows, contests, and trending hits.",
            stateOrRegion = "Dubai / UAE",
            country = "United Arab Emirates"
        ),
        Station(
            id = "desi_world_radio_usa",
            name = "Desi World Radio USA",
            streamUrl = "http://198.178.123.5:7016/;stream.mp3",
            language = "Punjabi",
            category = "Regional",
            frequency = "California Digital",
            description = "Broadcasting 24/7 from California to the North American South Asian diaspora with Punjabi bhangra and Bollywood.",
            stateOrRegion = "California / USA",
            country = "United States"
        ),
        Station(
            id = "radio_punjab_usa",
            name = "Radio Punjab USA & Canada",
            streamUrl = "http://harmanradio.net:8000/main_48.mp3",
            language = "Punjabi",
            category = "Regional",
            frequency = "North America 24x7",
            description = "Popular Punjabi community voice across California, Vancouver, Toronto, and Calgary with news, Gurbani, and Virsa.",
            stateOrRegion = "North America",
            country = "United States"
        ),
        Station(
            id = "radio_haanji_melbourne",
            name = "Radio Haanji 1674 AM Melbourne",
            streamUrl = "https://stream.zeno.fm/dbstwo3dvhhtv",
            language = "Punjabi",
            category = "Regional",
            frequency = "Melbourne 1674 AM",
            description = "Australia's favorite South Asian community radio station broadcasting across Melbourne and Sydney.",
            stateOrRegion = "Melbourne / Australia",
            country = "Australia"
        ),
        Station(
            id = "suno_fm_pakistan",
            name = "Suno FM 89.4 Pakistan",
            streamUrl = "http://162.244.80.118:4900/;stream.mp3",
            language = "Hindi",
            category = "Regional",
            frequency = "89.4 FM Pakistan",
            description = "Major South Asian FM network broadcasting Urdu pop, ghazals, talk, and regional melodies across Pakistan.",
            stateOrRegion = "Pakistan",
            country = "Pakistan"
        ),
        Station(
            id = "radio_foorti_bangladesh",
            name = "Radio Foorti 88.0 Dhaka",
            streamUrl = "https://stream.zeno.fm/2k6xfu1pvs8uv",
            language = "Bengali",
            category = "Regional",
            frequency = "Dhaka 88.0 FM",
            description = "Bangladesh's leading youth music station with Bengali modern pop, rock, and contemporary South Asian hits.",
            stateOrRegion = "Dhaka / Bangladesh",
            country = "Bangladesh"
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

    val REGION_FILTERS: List<RegionFilter> = listOf(
        RegionFilter("all", "All Regions", "🌍", RegionGroup.ALL, countryCode = "", description = "All Indian & world diaspora stations"),
        RegionFilter("national", "All India / National", "🇮🇳", RegionGroup.INDIA_STATE, countryCode = "IN", description = "National AIR & Bollywood hits"),
        RegionFilter("punjab", "Punjab & Chandigarh", "🌾", RegionGroup.INDIA_STATE, countryCode = "IN", description = "Bhangra, Gurbani & Punjabi folk"),
        RegionFilter("maharashtra", "Maharashtra & Mumbai", "🌊", RegionGroup.INDIA_STATE, countryCode = "IN", description = "Mumbai Bollywood, Asmita & Natya Sangeet"),
        RegionFilter("delhi", "Delhi NCR", "🏛️", RegionGroup.INDIA_STATE, countryCode = "IN", description = "National capital radio, Samachar & Gold"),
        RegionFilter("tamil_nadu", "Tamil Nadu", "🛕", RegionGroup.INDIA_STATE, countryCode = "IN", description = "Kollywood, Carnatic & Chennai Rainbow"),
        RegionFilter("kerala", "Kerala", "🌴", RegionGroup.INDIA_STATE, countryCode = "IN", description = "Mollywood, Yesudas classics & Kerala hits"),
        RegionFilter("karnataka", "Karnataka", "🌸", RegionGroup.INDIA_STATE, countryCode = "IN", description = "Sandalwood hits & Bengaluru Kannada"),
        RegionFilter("west_bengal", "West Bengal", "🐯", RegionGroup.INDIA_STATE, countryCode = "IN", description = "Rabindra Sangeet & Kolkata Geetanjali"),
        RegionFilter("gujarat", "Gujarat", "🪁", RegionGroup.INDIA_STATE, countryCode = "IN", description = "Garba, Dayro & Garvi Gujarat"),
        RegionFilter("telangana_ap", "Telangana & Andhra", "💎", RegionGroup.INDIA_STATE, countryCode = "IN", description = "Tollywood hits & Hyderabad Gold"),
        RegionFilter("uk", "United Kingdom", "🇬🇧", RegionGroup.GLOBAL_DIASPORA, countryCode = "GB", description = "Lyca Radio, Sunrise & British Asian Network"),
        RegionFilter("usa_canada", "USA & Canada", "🇺🇸", RegionGroup.GLOBAL_DIASPORA, countryCode = "US", description = "Desi World Radio & North American Punjabi"),
        RegionFilter("uae_gulf", "UAE & Gulf", "🇦🇪", RegionGroup.GLOBAL_DIASPORA, countryCode = "AE", description = "Dubai Mirchi 102.4 & City 1016 UAE"),
        RegionFilter("australia", "Australia & NZ", "🇦🇺", RegionGroup.GLOBAL_DIASPORA, countryCode = "AU", description = "Radio Haanji Melbourne & SBS South Asian"),
        RegionFilter("south_asia", "South Asia", "🌏", RegionGroup.GLOBAL_DIASPORA, countryCode = "PK", description = "Pakistan, Bangladesh & Nepal broadcasts")
    )

    val ONLINE_COUNTRIES: List<OnlineCountryOption> = listOf(
        OnlineCountryOption("IN", "India", "🇮🇳"),
        OnlineCountryOption("GB", "United Kingdom", "🇬🇧"),
        OnlineCountryOption("US", "United States", "🇺🇸"),
        OnlineCountryOption("AE", "UAE / Gulf", "🇦🇪"),
        OnlineCountryOption("CA", "Canada", "🇨🇦"),
        OnlineCountryOption("AU", "Australia", "🇦🇺"),
        OnlineCountryOption("PK", "Pakistan", "🇵🇰"),
        OnlineCountryOption("BD", "Bangladesh", "🇧🇩"),
        OnlineCountryOption("NP", "Nepal", "🇳🇵")
    )
}

data class RegionFilter(
    val id: String,
    val displayName: String,
    val flag: String,
    val group: RegionGroup,
    val countryCode: String = "IN",
    val description: String = ""
)

enum class RegionGroup {
    ALL,
    INDIA_STATE,
    GLOBAL_DIASPORA
}

data class OnlineCountryOption(
    val code: String,
    val name: String,
    val flag: String
)

object DeviceLocaleHelper {
    fun getSuggestedRegion(): RegionFilter {
        val deviceCountry = try {
            java.util.Locale.getDefault().country?.uppercase(java.util.Locale.ROOT) ?: "IN"
        } catch (_: Exception) {
            "IN"
        }
        return when (deviceCountry) {
            "GB", "UK" -> DefaultStations.REGION_FILTERS.first { it.id == "uk" }
            "US" -> DefaultStations.REGION_FILTERS.first { it.id == "usa_canada" }
            "CA" -> DefaultStations.REGION_FILTERS.first { it.id == "usa_canada" }
            "AE" -> DefaultStations.REGION_FILTERS.first { it.id == "uae_gulf" }
            "AU", "NZ" -> DefaultStations.REGION_FILTERS.first { it.id == "australia" }
            "PK", "BD", "NP", "LK" -> DefaultStations.REGION_FILTERS.first { it.id == "south_asia" }
            else -> DefaultStations.REGION_FILTERS.first { it.id == "national" }
        }
    }
}
