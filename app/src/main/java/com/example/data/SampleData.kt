package com.example.data

object SampleData {
    val tokyoData = CityIntelligence(
        cityName = "Tokyo",
        country = "Japan",
        summary = "Neo-modernist Tokyo discovered via 12,000 global internet data points, local forums, and public comments.",
        intelligenceDepth = 98.4,
        sentimentScore = 89,
        safetyGrade = "AAA",
        crowdLevel = "Moderate",
        authenticityScore = 95,
        popularityScore = 98,
        travelConfidenceScore = 96,
        hiddenGems = listOf(
            HiddenGem(
                name = "Golden Gai Midnight Jazz",
                type = "Bar",
                details = "A tiny, 4-seat historical bar on the second level of a dark wooden alleyway in Kabukicho. No signage; look for the red circle lantern.",
                lat = 35.6938,
                lng = 139.7046,
                rating = 4.9,
                proTip = "Arrive between 11 PM and midnight. There is a small 500 Yen cover charge but the standard highballs are exquisite."
            ),
            HiddenGem(
                name = "Yokokawa Tea Sanctuary",
                type = "Teahouse",
                details = "An organic, minimalist, audio-curated tea shop away from the Shibuya noise, serving single-origin matcha with retro acoustics.",
                lat = 35.6580,
                lng = 139.7016,
                rating = 4.8,
                proTip = "Whisper here: the tea host plays classic jazz vinyls in complete silence."
            ),
            HiddenGem(
                name = "Shimokitazawa Garage Bookcase",
                type = "Vintage Market",
                details = "An underground concrete bunker of local thrift clothes, vintage watches, and independent magazines.",
                lat = 35.6620,
                lng = 139.6670,
                rating = 4.7,
                proTip = "Negotiating is not customary, but buying double-sided vintage tees gets you a custom artist sticker."
            )
        ),
        restaurants = listOf(
            RestaurantInsight(
                name = "Rokurinsha Tsutamaru",
                style = "Street Ramen Counter",
                signatureDish = "Thick Broth Dipping Tsukemen",
                details = "Hidden in the underground Tokyo Station Ramen Street. It boils its pork bone and dried sardine broth for over 22 hours.",
                lat = 35.6811,
                lng = 139.7671,
                avgCost = "¥1,200",
                rating = 4.8
            ),
            RestaurantInsight(
                name = "Tempura Motoyoshi",
                style = "Elite Dining",
                signatureDish = "Uni (Sea Urchin) Tempura in Shiso leaf",
                details = "Michelin-recognized visual masterpiece where tempura is fried with liquid nitrogen pre-cooling, resulting in crispy glass coatings.",
                lat = 35.6652,
                lng = 139.7122,
                avgCost = "¥15,000",
                rating = 4.9
            )
        ),
        hotels = listOf(
            HotelInsight(
                name = "Aman Tokyo Sanctuary",
                type = "Luxury Palace",
                priceCategory = "Luxury Elite",
                avgPricePerNight = "¥180,000",
                details = "A zen masterpiece high above Otemachi. Basalt-lined hot baths, shoji paper sliding doors, and a lobby with a 30-meter high light-diffusing washi paper ceiling.",
                lat = 35.6853,
                lng = 139.7628,
                rating = 4.9,
                highlights = "Unbeatable views of Mt. Fuji during clear sunrises from the volcanic stone-rimmed pools."
            ),
            HotelInsight(
                name = "The Knot Shinjuku",
                type = "Tech Capsule & Boutique",
                priceCategory = "Smart Comfort",
                avgPricePerNight = "¥24,000",
                details = "A stylish mid-century design hotel overlooking Central Shinjuku Park. Active local bakery inside the lobby attracts writers and startup coders.",
                lat = 35.6895,
                lng = 139.6917,
                rating = 4.6,
                highlights = "Free hybrid city bicycles and an curated gallery space."
            ),
            HotelInsight(
                name = "Nine Hours Suidobashi",
                type = "Tech Capsule",
                priceCategory = "Budget",
                avgPricePerNight = "¥5,500",
                details = "Ultra-futuristic capsule hotel with monochromatic aesthetics. Offers smart-sleep analysis charts based on breathing rhythm monitors.",
                lat = 35.7020,
                lng = 139.7538,
                rating = 4.4,
                highlights = "Panoramic glass elevator looking directly over the Shinkansen rail tracks."
            )
        ),
        scamsAndSafety = listOf(
            ScamAlert(
                title = "Kabukicho Bar Tout Scams",
                scamType = "Scam",
                details = "Spokespeople representing 'all-you-can-drink' hidden sub-level clubs will lure you in, then present a secret bill of ¥50,000 in 'table charge fees' and coerce payment.",
                preventiveTip = "Never follow any street recruiter. If a bar seems hidden and has zero online presence, search elsewhere. Legitimate venues do not hire street barkers."
            ),
            ScamAlert(
                title = "Fake Monk Blessings",
                scamType = "Scam",
                details = "People dressed as Buddhist monks near Senso-ji Temple will forcefully hand you a gold prayer medallion or beaded bracelet, then aggressively demand ¥5,000 for 'maintenance'.",
                preventiveTip = "Ignore them, walk in the opposite direction. Do not stretch out your hand to accept any physical item, even as a gesture of friendliness."
            )
        ),
        youtubeInsights = listOf(
            YoutubeVideoInsight(
                creatorName = "Abroad in Japan",
                videoTitle = "12 Things NOT to Do in Tokyo (Unstated Etiquette)",
                keyExtraction = "Crucial warning: Speaking on subways is strictly frowned upon. Sidewalk smoking is illegal in major wards like Shibuya; use specified indoor smoking booths instead.",
                mentionedPlace = "Shibuya train station exits",
                confidenceScore = 95,
                sentiment = "Analytical / Warning"
            ),
            YoutubeVideoInsight(
                creatorName = "Paolo fromTokyo",
                videoTitle = "Deep Tokyo Hidden Pizza Bar in Chuo Ward",
                keyExtraction = "Revealed: On the third level of Mandarake complex, there is an interactive pizza place with space-cocktail menus that are completely off the standard guides.",
                mentionedPlace = "Pizza Bar on 38th",
                confidenceScore = 91,
                sentiment = "Highly Positive"
            )
        ),
        itineraries = listOf(
            TripPlan(
                planType = "Budget Friendly",
                totalCostEstimate = "¥8,500 / Day",
                days = listOf(
                    TripDay(
                        dayNumber = 1,
                        title = "Subcultural Backlanes & Vintage Shops",
                        activities = listOf(
                            TripActivity(
                                time = "Morning",
                                activityName = "Explore Senso-ji historical pathways early",
                                description = "Beat the massive crowds by arriving at 8:00 AM. Soak in the incense smoke from the center cauldrons.",
                                locationName = "Asakusa Senso-ji",
                                estimatedCost = "¥0",
                                transportation = "Ginza Subway Line (¥200)"
                            ),
                            TripActivity(
                                time = "Afternoon",
                                activityName = "Thrifting & Curry Tasting",
                                description = "Explore the retro streets of Shimokitazawa. Spend time reading in indie book shops and order a spice curry bowl.",
                                locationName = "Shimokitazawa",
                                estimatedCost = "¥1,800",
                                transportation = "Inokashira Line (¥180)"
                            ),
                            TripActivity(
                                time = "Evening",
                                activityName = "Metropolitan Government Building Observatory",
                                description = "Best sunset lookout over Tokyo completely for free. Skip the expensive Tokyo Skytree tickets.",
                                locationName = "Shinjuku Gov Chambers",
                                estimatedCost = "¥0",
                                transportation = "Oedo Line (¥220)"
                            )
                        )
                    )
                )
            ),
            TripPlan(
                planType = "Smart Comfort",
                totalCostEstimate = "¥28,000 / Day",
                days = listOf(
                    TripDay(
                        dayNumber = 1,
                        title = "Future Art Labs & Digital Sanctuaries",
                        activities = listOf(
                            TripActivity(
                                time = "Morning",
                                activityName = "teamLab Borderless Digital Exhibition",
                                description = "An immersive, tactile digital universe. Walk among lights reacting dynamically to your presence.",
                                locationName = "Azabudai Hills teamLab",
                                estimatedCost = "¥4,200",
                                transportation = "Hibiya Subway Line (¥200)"
                            ),
                            TripActivity(
                                time = "Afternoon",
                                activityName = "Tsutaya Books & Architectural Roam",
                                description = "Explore the stunning modern glass pavilion of Daikanyama T-Site, drinking matcha and browsing books.",
                                locationName = "Daikanyama T-Site",
                                estimatedCost = "¥1,500",
                                transportation = "Walk / local bus"
                            ),
                            TripActivity(
                                time = "Evening",
                                activityName = "Meiji-era Yakitori Vaults",
                                description = "Sit under the active brick train tracks. Savor chicken skewers prepared with premium Bincho charcoal.",
                                locationName = "Yurakucho Gado-shita",
                                estimatedCost = "¥3,500",
                                transportation = "Yamanote Rail Line (¥160)"
                            )
                        )
                    )
                )
            ),
            TripPlan(
                planType = "Luxury Elite",
                totalCostEstimate = "¥190,000 / Day",
                days = listOf(
                    TripDay(
                        dayNumber = 1,
                        title = "Exclusive Art, Craft, & Private Skylines",
                        activities = listOf(
                            TripActivity(
                                time = "Morning",
                                activityName = "VIP Private Imperial Palace Gardens",
                                description = "Private historical exploration led by an archive historian, walking through restricted defensive keep towers.",
                                locationName = "Imperial East Palace",
                                estimatedCost = "¥30,000",
                                transportation = "Private Chauffeur Sedan"
                            ),
                            TripActivity(
                                time = "Afternoon",
                                activityName = "Omotesando Bespoke Tea Blending & Fashion Studio",
                                description = "Custom scent-matching and tea formulation alongside a certified master tea blender in a private visual workshop.",
                                locationName = "Nezu Scent Pavilion",
                                estimatedCost = "¥25,000",
                                transportation = "Private Chauffeur Sedan"
                            ),
                            TripActivity(
                                time = "Evening",
                                activityName = "Omakase Sushi Master Experience & Helipad view",
                                description = "Taste 18 exquisite seasonal pieces drafted by a legendary third-generation sushi master in a secret 6-seat room.",
                                locationName = "Sushi Saito Reserve",
                                estimatedCost = "¥45,000",
                                transportation = "Private Chauffeur Sedan"
                            )
                        )
                    )
                )
            )
        ),
        localEtiquette = "Escalator standing is strictly on the left side in Tokyo. Avoid walking while eating; sip/bite next to the vending machine or stall where purchased.",
        weatherIntelligence = "May is exceptionally pleasant: daily ranges from 18°C to 24°C, minimal precipitation, beautiful breeze. Carry a light windbreaker for evenings.",
        localTransportation = "Yamanote Loop Line covers major nodes. Buy a dynamic Pasmo/Suica card on Apple Wallet for frictionless entry.",
        story = "The city is an endless obsidian grid of light. In the shadow of Shibuya's skyscrapers, paper lanterns flicker in century-old alleys. Tokyo doesn't just transition into the future; it folds history into its neon circuits, leaving clues for the curious traveler on every high-altitude rooftop and sub-level basement."
    )

    val parisData = CityIntelligence(
        cityName = "Paris",
        country = "France",
        summary = "Classic romanticism paired with underground subcultures researched via local French blogs, traveler forums, and historical guides.",
        intelligenceDepth = 97.4,
        sentimentScore = 88,
        safetyGrade = "BB+",
        crowdLevel = "Busy",
        authenticityScore = 91,
        popularityScore = 99,
        travelConfidenceScore = 90,
        hiddenGems = listOf(
            HiddenGem(
                name = "Le Caveau de la Huchette",
                type = "Jazz Cellar",
                details = "An underground stone cavern in the Latin Quarter dating back to the 16th century, playing live swing bebop inside ex-dungeon vaults.",
                lat = 48.8528,
                lng = 2.3464,
                rating = 4.8,
                proTip = "Arrive past 9:30 PM. Wear comfortable shoes; the underground dance floor is rocky and gets hot and energetic."
            ),
            HiddenGem(
                name = "The Petite Ceinture Greenline",
                type = "Park / Walking Track",
                details = "A lush, abandoned railway line looping around peripheral Paris, reclaimed by wildflowers, secret street artists, and quiet walkers.",
                lat = 48.8315,
                lng = 2.3211,
                rating = 4.7,
                proTip = "Walk the section starting at Villa du Bel-Air; the descent into the ivy-green railway trench is breathtaking."
            )
        ),
        restaurants = listOf(
            RestaurantInsight(
                name = "Du Pain et des Idées",
                style = "Artisanal Bakery",
                signatureDish = "Pistachio-Chocolate Snail Escargot pastry",
                details = "Preserved 1889 ceiling decors. Wood-oven baked sourdough and sweet pastries that are critically acclaimed by elite local food writers.",
                lat = 48.8712,
                lng = 2.3598,
                avgCost = "€6",
                rating = 4.8
            ),
            RestaurantInsight(
                name = "Chez L'Ami Jean",
                style = "Cozy Bistro",
                signatureDish = "Salted Caramel Rice Pudding (Riz au Lait)",
                details = "Generous, intense culinary experience overseen by Chef Stéphane Jego. Slinger of Basque-influenced comfort food.",
                lat = 48.8588,
                lng = 2.3082,
                avgCost = "€65",
                rating = 4.7
            )
        ),
        hotels = listOf(
            HotelInsight(
                name = "Hôtel de Crillon",
                type = "Luxury Palace",
                priceCategory = "Luxury Elite",
                avgPricePerNight = "€1,400",
                details = "Legendary 18th-century palace positioned at Place de la Concorde. Suites customized with antiques, silk tapestries, and Carrera marble bathrooms.",
                lat = 48.8672,
                lng = 2.3214,
                rating = 4.9,
                highlights = "Unrivaled private butler services and custom access to historical salons."
            ),
            HotelInsight(
                name = "Hôtel Caron de Beaumarchais",
                type = "Boutique",
                priceCategory = "Smart Comfort",
                avgPricePerNight = "€210",
                details = "Charming, historic styling in the heart of Le Marais. Designed like an active 18th-century French writer's drawing room with active antique harpsichords.",
                lat = 48.8569,
                lng = 2.3582,
                rating = 4.7,
                highlights = "Fresh croissants served directly inside your room in vintage silver baskets."
            )
        ),
        scamsAndSafety = listOf(
            ScamAlert(
                title = "Gold Ring Trick",
                scamType = "Scam",
                details = "A passerby pretends to find a gold ring on the gravel path in front of you, asks if you dropped it, then offers it as a gesture, eventually demanding clean cash for your 'good fortune'.",
                preventiveTip = "Keep walking. Do not pause. Say 'No' firmly and never permit them to show or touch your hands."
            ),
            ScamAlert(
                title = "Sacré-Cœur String Tying",
                scamType = "Scam",
                details = "People crowd around the steps leading to Sacré-Cœur and forcefully tie colorful string bracelets on your wrist, refusing to let go until you pay €20.",
                preventiveTip = "Keep hands in your coat pockets. Walk up via the secondary side stairs or use the funicular carriage to bypass them."
            )
        ),
        youtubeInsights = listOf(
            YoutubeVideoInsight(
                creatorName = "French Mornings with Elisa",
                videoTitle = "How Not to Behave Like an Obnoxious Tourist in Paris",
                keyExtraction = "Critical guideline: Always enter a Parisian boutique with a polite 'Bonjour'. Speaking too loudly in restaurants is considered offensive and instantly flags you.",
                mentionedPlace = "Local bakeries and bistros",
                confidenceScore = 93,
                sentiment = "Instructive / Cultural"
            )
        ),
        itineraries = listOf(
            TripPlan(
                planType = "Budget Friendly",
                totalCostEstimate = "€65 / Day",
                days = listOf(
                    TripDay(
                        dayNumber = 1,
                        title = "Historical Quarters & Canalside Ambiance",
                        activities = listOf(
                            TripActivity(
                                time = "Morning",
                                activityName = "Sunrise walk near Notre-Dame & Latin Quarter",
                                description = "Arrive before the tourists. Visit Shakespeare and Company library shop.",
                                locationName = "Notre-Dame Cathedral",
                                estimatedCost = "€0",
                                transportation = "Walk"
                            ),
                            TripActivity(
                                time = "Afternoon",
                                activityName = "Canal Saint-Martin Picnic",
                                description = "Buy cheese from Epicerie and fresh baguettes. Lounge on the iron bridges watching barges lock.",
                                locationName = "Canal Saint-Martin",
                                estimatedCost = "€15",
                                transportation = "Metro Line 5 (€2)"
                            )
                        )
                    )
                )
            ),
            TripPlan(
                planType = "Smart Comfort",
                totalCostEstimate = "€180 / Day",
                days = listOf(
                    TripDay(
                        dayNumber = 1,
                        title = "Unusual Galleries & Vintage Treasures",
                        activities = listOf(
                            TripActivity(
                                time = "Morning",
                                activityName = "Musée de l'Orangerie Water Lilies",
                                description = "Admire Monet's legendary large canvas murals inside dedicated elliptical white rooms.",
                                locationName = "Jardin des Tuileries",
                                estimatedCost = "€12",
                                transportation = "Metro Line 1"
                            ),
                            TripActivity(
                                time = "Afternoon",
                                activityName = "Saint-Ouen Flea Market Quest",
                                description = "Explore the largest vintage market in the world. Seek antique postcards, brass globes, and mid-century art.",
                                locationName = "Puces de Saint-Ouen",
                                estimatedCost = "€25",
                                transportation = "Metro Line 4"
                            )
                        )
                    )
                )
            ),
            TripPlan(
                planType = "Luxury Elite",
                totalCostEstimate = "€1,200 / Day",
                days = listOf(
                    TripDay(
                        dayNumber = 1,
                        title = "Châteaux Privilege & High-End Gastronomy",
                        activities = listOf(
                            TripActivity(
                                time = "Morning",
                                activityName = "Before-Hours Private Louvre Rooftop Tour",
                                description = "Access secret overlooking balconies escorted by a chief curator, examining architectural histories in absolute isolation.",
                                locationName = "The Louvre Curator Wings",
                                estimatedCost = "€400",
                                transportation = "Private Limousine"
                            ),
                            TripActivity(
                                time = "Evening",
                                activityName = "Private Seine Yacht Dining",
                                description = "Taste fine vintage wines curated alongside a Grand Cru sommelier inside a sleek luxury vessel sailing private lock loops.",
                                locationName = "Sailing Yacht Excellence",
                                estimatedCost = "€600",
                                transportation = "Private Limousine"
                            )
                        )
                    )
                )
            )
        ),
        localEtiquette = "Politeness is currency. Say 'Bonjour' when entering any establishment and 'Merci, bonne journée' when leaving. Keep voice volumes moderate in close dining spaces.",
        weatherIntelligence = "Expect crisp breeze and quick scatter showers during mid May (ranges from 11°C to 19°C). Bring an elegant umbrella.",
        localTransportation = "Use the Navigo Easy pass to ride the Métro system. Download 'Bonjour RATP' for accurate transit timers.",
        story = "Paris lies in the slow reflection of the Seine. Beyond the Eiffel's iron posture, there are forgotten railway tracks blanketed in green and sunlit stone courtyards where writers sit for hours. It is a city that yields its secrets not to those who rush, but to those who learn to wander in the slow scent of warm flour and historic amber."
    )

    val list = listOf(tokyoData, parisData)

    fun getSample(name: String): CityIntelligence? {
        return list.firstOrNull { it.cityName.equals(name, ignoreCase = true) }
    }
}
