package com.example.data.source

import com.example.data.model.AdventEntry
import com.example.data.model.ContentType
import com.example.data.model.DoorPattern
import com.example.data.model.DoorPlacement
import com.example.data.model.PlaylistTrack
import java.util.Calendar

/**
 * Single dedicated data source containing all 28 personal Advent Calendar entries
 * (December 5, 2026 – January 1, 2027) and their physical keepsake-box mosaic placements.
 *
 * IMPORTANT: All personal messages are preserved verbatim as written.
 */
object AdventCalendarDataSource {

    const val MOSAIC_COLUMNS = 5
    const val MOSAIC_ROWS = 11

    val entries: List<AdventEntry> = listOf(
        AdventEntry(
            dayNumber = 1,
            month = Calendar.DECEMBER,
            dayOfMonth = 5,
            year = 2026,
            dateLabel = "December 5",
            title = "ADVANCE BIRTHDAY GIFT",
            message = "Hi, baby di mo parin ako pinapansinn. This appyung ginagawa ko todayy. 2AM hehehe. Sanaa ma appreciate mo po kahit small gift ko lang po ito sayow.",
            contentType = ContentType.LETTER,
            placement = DoorPlacement(col = 0, row = 7, colSpan = 1, rowSpan = 1, pattern = DoorPattern.DIAGONAL_STRIPE)
        ),
        AdventEntry(
            dayNumber = 2,
            month = Calendar.DECEMBER,
            dayOfMonth = 6,
            year = 2026,
            dateLabel = "December 6",
            title = "HAPPY BIRTHDAY",
            message = "Happy birthday poo baby koo! Sanaa masaya ka po sa araw ng kaarawan mo poo. This is my small gift ko po sayo. I'm broke as fkk kaya eto na lang yung naisip ko i regalo sayoo. Simple advent calendar langg poo.",
            contentType = ContentType.LETTER,
            placement = DoorPlacement(col = 0, row = 1, colSpan = 2, rowSpan = 1, pattern = DoorPattern.CHEVRON)
        ),
        AdventEntry(
            dayNumber = 3,
            month = Calendar.DECEMBER,
            dayOfMonth = 7,
            year = 2026,
            dateLabel = "December 7",
            title = "THINGS I APPRECIATED ABOUT YOU",
            message = "There's a lot of things i appreciate about you baby. Pero if your going to ask eto eto. First, I appreciate how understanding you are. Even tho may Hindi pagkakaintindihan kaya mo po makipagkumbaba. Second, I appreciate how you appreciate small things. Feel ko kahit small lang din tong gift ko na to, appreciated mo parin. And lasstt, I appreciate yung pagtulong mo po saakin. I know na ang dami mo nang natulong sakin. Financially, mentally, emotionally, At iba pa. Kaya greatfull po ako na kasama po kita right now.",
            contentType = ContentType.LETTER,
            placement = DoorPlacement(col = 0, row = 3, colSpan = 1, rowSpan = 1, pattern = DoorPattern.HORIZONTAL_STRIPE)
        ),
        AdventEntry(
            dayNumber = 4,
            month = Calendar.DECEMBER,
            dayOfMonth = 8,
            year = 2026,
            dateLabel = "December 8",
            title = "A QUESTION FOR YOU?",
            message = "Chuchupain mo bako? Eme. A question for you po. How do you handle problems about yourself? Ey",
            contentType = ContentType.QUESTION,
            placement = DoorPlacement(col = 1, row = 3, colSpan = 1, rowSpan = 1, pattern = DoorPattern.POLKA_DOTS)
        ),
        AdventEntry(
            dayNumber = 5,
            month = Calendar.DECEMBER,
            dayOfMonth = 9,
            year = 2026,
            dateLabel = "December 9",
            title = "A MEMORY I'LL NEVER FORGET",
            message = "Marami baby pero siguro yung pinaka is yung first time kitang hinatid nun. Tapos first holding hands din natin yun sa leland hehe.",
            contentType = ContentType.LETTER,
            placement = DoorPlacement(col = 0, row = 0, colSpan = 3, rowSpan = 1, pattern = DoorPattern.MARBLE)
        ),
        AdventEntry(
            dayNumber = 6,
            month = Calendar.DECEMBER,
            dayOfMonth = 10,
            year = 2026,
            dateLabel = "December 10",
            title = "COMPLIMENTS",
            message = "Ang ganda mo po baby, idk if nakikita mo po. One of the reason i like you po. Also, your hair dun po talaga me na fall sayo nun, and apak bango mo po. i love you !",
            contentType = ContentType.LETTER,
            placement = DoorPlacement(col = 1, row = 7, colSpan = 1, rowSpan = 1, pattern = DoorPattern.SCALLOP)
        ),
        AdventEntry(
            dayNumber = 7,
            month = Calendar.DECEMBER,
            dayOfMonth = 11,
            year = 2026,
            dateLabel = "December 11",
            title = "SOMETHING THAT REMINDS ME OF YOU",
            message = "Maraming bagay po eh like color pink, oreo, etc. When i see pink talaga naiisip po kita aga cuzz it ur favorite colorr. Oreo po i know how you super like oreo kaya it reminds me of you.",
            contentType = ContentType.LETTER,
            placement = DoorPlacement(col = 3, row = 1, colSpan = 2, rowSpan = 2, pattern = DoorPattern.MARBLE)
        ),
        AdventEntry(
            dayNumber = 8,
            month = Calendar.DECEMBER,
            dayOfMonth = 12,
            year = 2026,
            dateLabel = "December 12",
            title = "A PLAYLIST FOR YOU",
            message = "Four songs that remind me of us. Tap any track to listen, or save your favorite link below.",
            contentType = ContentType.PLAYLIST,
            placement = DoorPlacement(col = 0, row = 4, colSpan = 1, rowSpan = 1, pattern = DoorPattern.SNOWFLAKES),
            playlistTracks = listOf(
                PlaylistTrack(
                    id = "happiness",
                    title = "Happiness",
                    artist = "Rex Orange County",
                    defaultUrl = "https://open.spotify.com/search/Happiness%20Rex%20Orange%20County"
                ),
                PlaylistTrack(
                    id = "blue",
                    title = "Blue",
                    artist = "Yung Kai",
                    defaultUrl = "https://open.spotify.com/search/Blue%20Yung%20Kai"
                ),
                PlaylistTrack(
                    id = "evening_glow",
                    title = "Evening Glow",
                    artist = "Wave to Earth",
                    defaultUrl = "https://open.spotify.com/search/Evening%20Glow%20Wave%20to%20Earth"
                ),
                PlaylistTrack(
                    id = "love_songs",
                    title = "Love Songs",
                    artist = "Kaash Paige",
                    defaultUrl = "https://open.spotify.com/search/Love%20Songs%20Kaash%20Paige"
                )
            )
        ),
        AdventEntry(
            dayNumber = 9,
            month = Calendar.DECEMBER,
            dayOfMonth = 13,
            year = 2026,
            dateLabel = "December 13",
            title = "FUNNY SIDE OF US",
            message = "I like when nag haharutan po tayo lagi habang pauwi or may pupuntahan. It just feel nice na ganun hehehe. I like it",
            contentType = ContentType.LETTER,
            placement = DoorPlacement(col = 4, row = 7, colSpan = 1, rowSpan = 2, pattern = DoorPattern.MARBLE)
        ),
        AdventEntry(
            dayNumber = 10,
            month = Calendar.DECEMBER,
            dayOfMonth = 14,
            year = 2026,
            dateLabel = "December 14",
            title = "THINGS I WANT YOU TO KNOW",
            message = "Always remember every single one of these, baby.",
            contentType = ContentType.ANIMATED_CARDS,
            placement = DoorPlacement(col = 0, row = 5, colSpan = 1, rowSpan = 1, pattern = DoorPattern.GIFT_BOW),
            cardItems = listOf(
                "I miss you",
                "I love you",
                "I don't want you to hurt urself",
                "If you have something po napinag dadanan you can always talk to me baby",
                "I don't want you to get hurt by others",
                "I don't want this, ayoko po ng nasasaktan ka po ng iba, parang sinaktan nadin nila ako baby. Kaaway mo kaaway ko"
            )
        ),
        AdventEntry(
            dayNumber = 11,
            month = Calendar.DECEMBER,
            dayOfMonth = 15,
            year = 2026,
            dateLabel = "December 15",
            title = "MY FAVORITE PICTURE OF YOU",
            message = "Stolen picture sya baby hehe. Ewann ko bakit ko want to ehhh. Eto lang talaga pinaka fav kk",
            contentType = ContentType.POLAROID_PHOTO,
            placement = DoorPlacement(col = 0, row = 6, colSpan = 1, rowSpan = 1, pattern = DoorPattern.MARBLE)
        ),
        AdventEntry(
            dayNumber = 12,
            month = Calendar.DECEMBER,
            dayOfMonth = 16,
            year = 2026,
            dateLabel = "December 16",
            title = "IF WE COULD GO ANYWHERE",
            message = "I would go to our own in the future, i want to rest there with you, and just rest. If I'm being realistic i want to go first to South korea, and next sa Japan. Dream countries natin. Pero wala paring tatalo sa Gome sweet home natin if ever.",
            contentType = ContentType.LETTER,
            placement = DoorPlacement(col = 3, row = 0, colSpan = 2, rowSpan = 1, pattern = DoorPattern.MARBLE)
        ),
        AdventEntry(
            dayNumber = 13,
            month = Calendar.DECEMBER,
            dayOfMonth = 17,
            year = 2026,
            dateLabel = "December 17",
            title = "YOUR SUPERPOWERS",
            message = "Your superpowers is to make people around you be okay, comfort power ba kumbaga. Because you can easily understand someone's feelings eh, that's make tou easily to comfort someone hehe",
            contentType = ContentType.LETTER,
            placement = DoorPlacement(col = 1, row = 6, colSpan = 1, rowSpan = 1, pattern = DoorPattern.MARBLE)
        ),
        AdventEntry(
            dayNumber = 14,
            month = Calendar.DECEMBER,
            dayOfMonth = 18,
            year = 2026,
            dateLabel = "December 18",
            title = "A LETTER FOR A BAD DAY",
            message = "I know you had a bad day right now, but don't let it eat you. Let's just say it happen for a reason baby, and hindi pa po end ng mundo mo eto. For now rest mo po muna sarili mo, and patulog labanan eto pag maayos kana. Pag pagod mag pahinga, pag kaya na ulit goo. Yun lang po gawin moo. i love you",
            contentType = ContentType.LETTER,
            placement = DoorPlacement(col = 2, row = 5, colSpan = 2, rowSpan = 1, pattern = DoorPattern.CHEVRON)
        ),
        AdventEntry(
            dayNumber = 15,
            month = Calendar.DECEMBER,
            dayOfMonth = 19,
            year = 2026,
            dateLabel = "December 19",
            title = "MY FAVORITE THINGS ABOUT YOU",
            message = "Uhh, i like everything in you baby. Pinaka gusto ko po yung ugali moo. Wait parang naulit to sa listahan ko. Okay nayan, Yun po ugali mo poo, and how understanding youuvaree hehhee. Ps. Mag 3am na katakot",
            contentType = ContentType.LETTER,
            placement = DoorPlacement(col = 1, row = 4, colSpan = 1, rowSpan = 2, pattern = DoorPattern.SNOWFLAKES)
        ),
        AdventEntry(
            dayNumber = 16,
            month = Calendar.DECEMBER,
            dayOfMonth = 20,
            year = 2026,
            dateLabel = "December 20",
            title = "RANDOM",
            message = "Antok nako baby, i miss you na you ghosted me hehehe. I LOVEEE YOUUU SO MUCHHH KAYA MO YANN IF MAY PINAGDADAANAN KA POO MWAMWA",
            contentType = ContentType.LETTER,
            placement = DoorPlacement(col = 0, row = 2, colSpan = 2, rowSpan = 1, pattern = DoorPattern.VERTICAL_STRIPE)
        ),
        AdventEntry(
            dayNumber = 17,
            month = Calendar.DECEMBER,
            dayOfMonth = 21,
            year = 2026,
            dateLabel = "December 21",
            title = "OUR WHAT IFS QUESTIONS",
            message = "Parang wala naman babyy. You can asskk mee pooo if youu havee. Pag nabasa mo na diss asskk mo mee",
            contentType = ContentType.QUESTION,
            placement = DoorPlacement(col = 2, row = 6, colSpan = 1, rowSpan = 1, pattern = DoorPattern.MARBLE)
        ),
        AdventEntry(
            dayNumber = 18,
            month = Calendar.DECEMBER,
            dayOfMonth = 22,
            year = 2026,
            dateLabel = "December 22",
            title = "CHRISTMAS WISH",
            message = "Christmas wishh koo iss good health for our family's. Everyone's family's. Sana walang mangyaring sakuna or masamang pangyayari. Great finance for all of uss, and more blessings to comee.",
            contentType = ContentType.LETTER,
            placement = DoorPlacement(col = 3, row = 3, colSpan = 2, rowSpan = 1, pattern = DoorPattern.GARLAND)
        ),
        AdventEntry(
            dayNumber = 19,
            month = Calendar.DECEMBER,
            dayOfMonth = 23,
            year = 2026,
            dateLabel = "December 23",
            title = "10 REASONS TO SMILE",
            message = "Tap or reveal each reason one by one.",
            contentType = ContentType.REASONS_LIST,
            placement = DoorPlacement(col = 2, row = 7, colSpan = 2, rowSpan = 2, pattern = DoorPattern.MARBLE),
            cardItems = listOf(
                "1. Pogi ako",
                "2. Mahal kita baby sobra",
                "3. Di pa po end ng earthh kaya mo hann",
                "4. Nandito lang pi ako sa tabii moo",
                "5. Mahall kitaa",
                "6. Because I'm smiling too",
                "7. Because happiness is good for youu",
                "8. Because it's a goodd dayy",
                "9. May good na nangyarij",
                "10. Dahil Masaya tayong magkasama"
            )
        ),
        AdventEntry(
            dayNumber = 20,
            month = Calendar.DECEMBER,
            dayOfMonth = 24,
            year = 2026,
            dateLabel = "December 24",
            title = "CHRISTMAS EVE SPECIAL",
            message = "Christmas mass evee naa wooooooo merry Christmas everyoneeeeeeeee iloveyouuu",
            contentType = ContentType.CHRISTMAS_EVE,
            placement = DoorPlacement(col = 4, row = 6, colSpan = 1, rowSpan = 1, pattern = DoorPattern.SCALLOP)
        ),
        AdventEntry(
            dayNumber = 21,
            month = Calendar.DECEMBER,
            dayOfMonth = 25,
            year = 2026,
            dateLabel = "December 25",
            title = "MERRY CHRISTMAS",
            message = "Merry Christmas to all of uss, sanaa more blessings sana tumangkad ka pa. Pera pera walang sakit andd walang bad. Na pangyayariiii eatt kaww",
            contentType = ContentType.CHRISTMAS_EVE,
            placement = DoorPlacement(col = 3, row = 4, colSpan = 1, rowSpan = 1, pattern = DoorPattern.POLKA_DOTS)
        ),
        AdventEntry(
            dayNumber = 22,
            month = Calendar.DECEMBER,
            dayOfMonth = 26,
            year = 2026,
            dateLabel = "December 26",
            title = "THINGS I HOPE YOU EXPERIENCE",
            message = "Makamit ang hinahangad mo po sa life mo po. Biyayaan ka po ng magandang health, and makuha lahat ng gusto mo. Makapag travel everywhere you want. Financially stable din hehe",
            contentType = ContentType.LETTER,
            placement = DoorPlacement(col = 4, row = 4, colSpan = 1, rowSpan = 2, pattern = DoorPattern.CHRISTMAS_TREE)
        ),
        AdventEntry(
            dayNumber = 23,
            month = Calendar.DECEMBER,
            dayOfMonth = 27,
            year = 2026,
            dateLabel = "December 27",
            title = "A LITTLE TIME CAPSULE",
            message = "Prediction nalang to hehe, tayo parin no? Panis ka boii. Stay stroong satinn",
            contentType = ContentType.TIME_CAPSULE,
            placement = DoorPlacement(col = 3, row = 6, colSpan = 1, rowSpan = 1, pattern = DoorPattern.GIFT_BOW)
        ),
        AdventEntry(
            dayNumber = 24,
            month = Calendar.DECEMBER,
            dayOfMonth = 28,
            year = 2026,
            dateLabel = "December 28",
            title = "OUR DREAM DAY",
            message = "I imagine our dream day when kaya na natin gawin lahat ng want natin. Nabibili na natin ang lahat ng want natin, and kaya na nating tumulong sa family natin",
            contentType = ContentType.LETTER,
            placement = DoorPlacement(col = 0, row = 8, colSpan = 2, rowSpan = 1, pattern = DoorPattern.GARLAND)
        ),
        AdventEntry(
            dayNumber = 25,
            month = Calendar.DECEMBER,
            dayOfMonth = 29,
            year = 2026,
            dateLabel = "December 29",
            title = "THANK YOU FOR BEING",
            message = "Understanding baby ko, paulit ulit me pero kasi dun me pinaka greatful poo. i love youuuu",
            contentType = ContentType.LETTER,
            placement = DoorPlacement(col = 0, row = 9, colSpan = 2, rowSpan = 2, pattern = DoorPattern.MARBLE)
        ),
        AdventEntry(
            dayNumber = 26,
            month = Calendar.DECEMBER,
            dayOfMonth = 30,
            year = 2026,
            dateLabel = "December 30",
            title = "BEFORE THE YEAR ENDS",
            message = "I want you to know that nothing will ever change what we have right now. I still love you super, and hindi magbabago yun. i love you",
            contentType = ContentType.LETTER,
            placement = DoorPlacement(col = 2, row = 9, colSpan = 3, rowSpan = 1, pattern = DoorPattern.SCALLOP)
        ),
        AdventEntry(
            dayNumber = 27,
            month = Calendar.DECEMBER,
            dayOfMonth = 31,
            year = 2026,
            dateLabel = "December 31",
            title = "ONE LAST NIGHT OF THE YEAR",
            message = "Last night babyyy, I love you so much, and mag enjoy ka dyann babyy iloveyou",
            contentType = ContentType.NEW_YEARS_EVE,
            placement = DoorPlacement(col = 2, row = 10, colSpan = 3, rowSpan = 1, pattern = DoorPattern.SNOWFLAKES)
        ),
        AdventEntry(
            dayNumber = 28,
            month = Calendar.JANUARY,
            dayOfMonth = 1,
            year = 2027,
            dateLabel = "January 1",
            title = "NEW CHAPTER",
            message = "Babyy, new yearr naa. New chapter for us, to do something to make something better. I love you po, this is the time we can improve ourselves baby. I love you, this year din sana ay walang masamang mangyari saatin. Kung kinaya natin last year this year kakayanin din po natin babyy. New chapter less gooo I LOVE YOUUU",
            contentType = ContentType.FINALE,
            placement = DoorPlacement(
                col = 2,
                row = 1,
                colSpan = 1,
                rowSpan = 4,
                pattern = DoorPattern.MARBLE,
                badgeOnMarbleDirectly = true
            )
        )
    )

    fun entryForDay(dayNumber: Int): AdventEntry? = entries.find { it.dayNumber == dayNumber }
}
