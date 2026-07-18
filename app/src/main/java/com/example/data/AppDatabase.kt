package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [Tribe::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun tribeDao(): TribeDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "sudan_tribes_database"
                )
                .addCallback(AppDatabaseCallback(scope))
                .build()
                INSTANCE = instance
                instance
            }
        }

        fun getInitialTribes(): List<Tribe> {
            return listOf(
                Tribe(
                    id = "jaalin",
                    nameAr = "الجعليون",
                    nameEn = "Ja'alin",
                    regionAr = "شمال ووسط السودان",
                    regionEn = "Northern & Central Sudan",
                    lifestyleAr = "زراعي وحضري مستقر",
                    lifestyleEn = "Sedentary Agriculture & Urban",
                    historyAr = "تعد مجموعة الجعليين من كبرى المجموعات في شمال ووسط السودان على طول ضفاف نهر النيل. ينتسبون تاريخياً إلى إبراهيم جعل، ولهم إرث ممتد في مقاومة الاستعمار وإقامة الممالك والدويلات الزراعية والتجارية الشهيرة مثل مملكة شندي ومملكة المتمة.",
                    historyEn = "The Ja'alin are one of the largest ethnic groups in northern and central Sudan, living along the Nile. Historically tracing lineage to Ibrahim Ja'al, they have a rich history of establishing powerful agricultural and trade kingdoms such as the Shendi and Metemma Sultanates.",
                    locationsAr = "ولاية نهر النيل (شندي، المتمة، الدامر، أبو حمد)، والولاية الشمالية، وأجزاء من ولاية الخرطوم والجزيرة.",
                    locationsEn = "River Nile State (Shendi, Metemma, Al-Damar, Abu Hamad), Northern State, and parts of Khartoum and Gezira states.",
                    traditionsAr = "اشتهروا برقصة 'العرضة' السودانية الحماسية بالسيف، والجلد بالسوط في مناسبات الزواج كدليل على الشجاعة والجلد والتحمل (الركزة)، ولهم زي تقليدي مميز يتمثل في الجلابية والعمامة والشال الأبيض.",
                    traditionsEn = "Famous for the energetic 'Ardah' sword dance, and the traditional custom of whipping ('Rakza') during weddings as a show of bravery and endurance. Their traditional attire includes the Jalabiya, Turban (Imma), and shawl.",
                    languagesAr = "اللغة العربية بلهجة جعليّة مميزة وفصيحة.",
                    languagesEn = "Arabic with a distinct and rich Ja'ali dialect."
                ),
                Tribe(
                    id = "beja",
                    nameAr = "البجا",
                    nameEn = "Beja",
                    regionAr = "شرق السودان",
                    regionEn = "Eastern Sudan",
                    lifestyleAr = "رعوي وشبه رعوي",
                    lifestyleEn = "Pastoral & Semi-nomadic",
                    historyAr = "البجا هم من أقدم شعوب أفريقيا، سكنوا شرق السودان وتلال البحر الأحمر منذ آلاف السنين (منذ عهد الفراعنة حيث عرفوا باسم الميدجاي). اشتهروا بالفروسية والقوة البدنية وحمايتهم لثغور السودان الشرقية، وشاركوا ببسالة في الثورة المهدية تحت قيادة الأمير عثمان دقنة.",
                    historyEn = "The Beja are among the oldest indigenous peoples of Africa, inhabiting eastern Sudan and the Red Sea hills for millennia (known to ancient Egyptians as Medjay). Renowned for their bravery and horsemanship, they played a heroic role in the Mahdist revolution under leader Osman Digna.",
                    locationsAr = "ولايات البحر الأحمر (بورتسودان، سواكن، سنكات)، وكسلا، والقضارف.",
                    locationsEn = "Red Sea State (Port Sudan, Suakin, Sinkat), Kassala, and Gedaref.",
                    traditionsAr = "تتميز مجتمعات البجا برقصة السيف البجاوية الفريدة، وتناول قهوة 'الجبنة' الشهيرة بطقوسها الخاصة، وتصفيف الشعر الكثيف المميز للشباب (المعروف بـ الهامبورت)، ورعاية الإبل ذات السلالات الأصيلة (مثل إبل البشاريين).",
                    traditionsEn = "Distinctive for their traditional sword dance, the famous 'Jabana' coffee ceremony with its special rituals, the signature fluffy hairstyle ('Hambort'), and herding elite camel breeds like the Bishari.",
                    languagesAr = "لغة البداويت (التبداوية) الأصيلة، وهي لغة كوشية قديمة، إلى جانب العربية.",
                    languagesEn = "The ancient Cushitic language Beja (Bedawiyet), alongside Arabic."
                ),
                Tribe(
                    id = "nuba",
                    nameAr = "النوبة",
                    nameEn = "Nuba",
                    regionAr = "جنوب كردفان (جبال النوبة)",
                    regionEn = "South Kordofan (Nuba Mountains)",
                    lifestyleAr = "زراعي جبلي مستقر",
                    lifestyleEn = "Mountain Agriculture",
                    historyAr = "مجموعة من القبائل الأفريقية العريقة التي تقطن جبال النوبة بجنوب كردفان. تتميز هذه المجموعة بتنوعها الهائل وثقافتها الضاربة في القدم، وتماسكها المجتمعي الفريد حيث يعيش المسلمون والمسيحيون وأصحاب المعتقدات المحلية في وئام وانسجام تام.",
                    historyEn = "A collection of ancient African ethnic groups inhabiting the Nuba Mountains in South Kordofan. They are characterized by immense diversity, ancient cultural heritage, and exceptional social harmony between Muslims, Christians, and traditional beliefs.",
                    locationsAr = "ولاية جنوب كردفان (كادوقلي، الدلنج، رشاد، تلودي).",
                    locationsEn = "South Kordofan State (Kadugli, Dilling, Rashad, Talodi).",
                    traditionsAr = "تعد رياضة 'المصارعة النوبية' من أشهر تقاليدهم التاريخية وتجذب آلاف المشاهدين، بالإضافة إلى احتفالات الحصاد التقليدية (السبر) التي تصاحبها الرقصات والأهازيج الإيقاعية على أصوات الطبول والآلات النحاسية.",
                    traditionsEn = "Traditional 'Nuba Wrestling' is their most iconic sport, drawing thousands of spectators, alongside the harvest festivals ('Sibr') celebrated with rhythmic dances to the beat of drums and brass horns.",
                    languagesAr = "أكثر من 40 لغة نوبية محلية تتبع لعائلات لغوية مختلفة، إلى جانب اللغة العربية كلغة تواصل.",
                    languagesEn = "Over 40 indigenous Nuba languages from diverse linguistic families, with Arabic serving as the lingua franca."
                ),
                Tribe(
                    id = "fur",
                    nameAr = "الفور",
                    nameEn = "Fur",
                    regionAr = "غرب السودان (دارفور)",
                    regionEn = "Western Sudan (Darfur)",
                    lifestyleAr = "زراعي مستقر",
                    lifestyleEn = "Sedentary Agriculture",
                    historyAr = "قبيلة الفور هي القبيلة التاريخية التي اشتُق منها اسم إقليم 'دارفور' (أي ديار الفور). أسسوا سلطنة دارفور الإسلامية الشهيرة التي حكمت الإقليم لقرون، واشتهر سلاطينها (مثل السلطان علي دينار) بكسوة الكعبة المشرفة وإرسال المحامل السنوية إلى الأراضي المقدسة وحفر آبار علي بالمدينة المنورة.",
                    historyEn = "The Fur are the historic community from which the region of 'Darfur' (Abode of the Fur) gets its name. They founded the historic Islamic Sultanate of Darfur. Notable sultans like Ali Dinar are celebrated for preparing the Kaaba cover and sending annual caravans to the Holy Lands.",
                    locationsAr = "ولاية وسط دارفور (جبل مرة)، ولاية غرب دارفور، وولاية شمال دارفور (الفاشر).",
                    locationsEn = "Central Darfur (Jebel Marra), West Darfur, and North Darfur (El Fasher) states.",
                    traditionsAr = "يشتهر الفور بزراعة المدرجات الجبلية الخصبة في جبل مرة (مثل البرتقال والتفاح والحبوب). ولهم عادات اجتماعية غنية مثل نفير البناء والزراعة، ورقصات إيقاعية كالعجيرة والفرنقب، ومصنوعات الخزف والقش اليدوية الملونة.",
                    traditionsEn = "Famous for terraced mountain agriculture on Jebel Marra (growing citrus and grains). They hold deep social traditions such as community-help networks ('Nafeer'), rhythmic dances (Agaira and Firangab), and colorful hand-woven straw crafts.",
                    languagesAr = "لغة الفور (الفوراوية) المحلية العريقة، بالإضافة إلى اللغة العربية.",
                    languagesEn = "The indigenous Fur language, alongside Arabic."
                ),
                Tribe(
                    id = "nubians",
                    nameAr = "النوبيون",
                    nameEn = "Nubians",
                    regionAr = "أقصى شمال السودان",
                    regionEn = "Far Northern Sudan",
                    lifestyleAr = "زراعي نهري وحضري",
                    lifestyleEn = "Nile-River Agriculture & Urban",
                    historyAr = "يمتد تاريخ النوبيين (المحس، الدناقلة، الحلفاويين) في شمال السودان إلى آلاف السنين، وهم ورثة حضارة كوش ومروي العظيمة وحضارات نبتة والمقرة والعلّوة. بنوا الأهرامات والمعابد التاريخية على ضفاف النيل وارتبطوا بالأرض والزراعة المعتمدة على الساقية النوبية القديمة.",
                    historyEn = "Nubians (including Mahas, Danagla, Halfaween) boast a heritage spanning thousands of years in northern Sudan, as heirs to the ancient Kingdom of Kush, Meroë, Napata, and medieval civilizations. They built historical pyramids along the Nile.",
                    locationsAr = "الولاية الشمالية (دنقلا، كرمة، دلقو، حلفا) وولاية نهر النيل.",
                    locationsEn = "Northern State (Dongola, Kerma, Delgo, Wadi Halfa) and River Nile State.",
                    traditionsAr = "تتميز بيوتهم النوبية بنقوشها ورسوماتها الملونة الزاهية على البوابات والحوائط، ولهم فنون موسيقية مميزة تعتمد على آلة 'الطنبور' النوبي وإيقاعات الطبول الهادئة، واشتهروا بالطيبة والأمانة وحبهم للسلام والترابط الأسري.",
                    traditionsEn = "Famous for their distinct, brightly painted mud-brick houses decorated with geometric patterns. Their music relies on the 'Tambour' (lyre) and gentle drum rhythms, and they are widely renowned for their peaceful nature and strong family bonds.",
                    languagesAr = "اللغات النوبية العريقة (اللهجة المحسية والدنقلاوية الكنزية)، بجانب العربية.",
                    languagesEn = "The ancient Nubian languages (Nobiin/Mahas and Dongolawi), alongside Arabic."
                ),
                Tribe(
                    id = "baggara",
                    nameAr = "البقارة",
                    nameEn = "Baggara",
                    regionAr = "كردفان ودارفور",
                    regionEn = "Kordofan & Darfur",
                    lifestyleAr = "رعوي متنقل (رعاة البقر)",
                    lifestyleEn = "Nomadic Cattle Pastoralists",
                    historyAr = "مجموعة قبائل عربية رعوية تقطن سهول السافانا الغنية في كردفان ودارفور (كالمسيرية والرزيقات). سموا بالبقارة لاعتمادهم الأساسي على تربية الأبقار والماشية. تميزوا بالفروسية والشجاعة والمهارة القتالية العالية، وشكلوا العمود الفقري لجيوش الثورة المهدية وحرروا الخرطوم بقيادة الخليفة عبد الله التعايشي.",
                    historyEn = "A group of pastoralist Arab tribes living in the rich savanna plains of Kordofan and Darfur (such as Messiriya and Rizeigat). Named Baggara due to their focus on cattle herding. Known for equestrian skills and bravery, they formed the core of the Mahdist army under Khalifa Abdallahi Al-Ta'isha.",
                    locationsAr = "ولايات جنوب وغرب كردفان، وولايات شرق وجنوب دارفور (الضعين، نيالا، بابنوسة).",
                    locationsEn = "South & West Kordofan, and East & South Darfur states (Babanusa, Nyala, Ed Daein).",
                    traditionsAr = "اشتهروا بفروسيتهم وركوب الخيل والجمال في الاحتفالات والمناسبات، ولهم تراث شعبي رائع يتمثل في غناء 'المردوم' السريع الذي يعتمد على نقرات الأرجل القوية والإيقاع اللفظي، وبيوتهم الجلدية المتنقلة المزينة يدوياً (الشُّقّاق).",
                    traditionsEn = "Famous for their expert equestrian culture, and a unique folkloric music and dance called 'Al-Mardoum' featuring rapid foot tapping and energetic chants, as well as beautifully decorated portable leather tents ('Shuqaq').",
                    languagesAr = "اللغة العربية بلهجة بقارية بدوية فصيحة وغنية بالتعابير العربية القديمة.",
                    languagesEn = "Arabic with a rich Baggara nomadic dialect containing classical Arabic terms."
                ),
                Tribe(
                    id = "rashaida",
                    nameAr = "الرشايدة",
                    nameEn = "Rashaida",
                    regionAr = "شرق السودان",
                    regionEn = "Eastern Sudan",
                    lifestyleAr = "رعوي متنقل (رعاة الإبل)",
                    lifestyleEn = "Nomadic Camel Pastoralists",
                    historyAr = "قبيلة عربية هاجرت من شبه الجزيرة العربية (الحجاز) إلى ساحل البحر الأحمر بشرق السودان في منتصف القرن التاسع عشر (عام 1846م تقريباً). حافظت القبيلة بشكل مدهش على هويتها البدوية الأصيلة، واشتهروا بالتجارة وتربية أنقى سلالات الهجن والجمال والفروسية.",
                    historyEn = "An Arab tribe that migrated from the Hejaz (Arabian Peninsula) to the Red Sea coast of Eastern Sudan in the mid-19th century (around 1846). They have remarkably preserved their authentic nomadic Bedouin identity, and are famous for trade and breeding pure-bred camels.",
                    locationsAr = "ولايات البحر الأحمر، وكسلا، والقضارف، وأجزاء من نهر النيل.",
                    locationsEn = "Red Sea, Kassala, Gedaref, and parts of River Nile states.",
                    traditionsAr = "تتميز نساؤهم بالبرقع المطرز بالخرز الملون والفضة، والفساتين ذات اللونين الأحمر والأسود المزركشة بشكل معقد. كما يشتهر الرشايدة بسباقات الهجن السنوية التي تجذب المهتمين من مختلف الدول، ورقصاتهم البدوية بالسيف والبنادق.",
                    traditionsEn = "Their women wear beautiful, intricate hand-embroidered veils with silver beads, and distinctive red-and-black dresses. They are globally famous for organizing traditional camel racing festivals, and their Bedouin sword and rifle dances.",
                    languagesAr = "اللغة العربية بلهجة حجازية بدوية أصيلة ومميزة.",
                    languagesEn = "Arabic with an authentic Hijazi Bedouin dialect."
                ),
                Tribe(
                    id = "masalit",
                    nameAr = "المساليت",
                    nameEn = "Masalit",
                    regionAr = "أقصى غرب السودان",
                    regionEn = "Far Western Sudan",
                    lifestyleAr = "زراعي مستقر",
                    lifestyleEn = "Sedentary Agriculture",
                    historyAr = "قبيلة عريقة تقطن منطقة غرب دارفور، وعُرفت تاريخياً بـ 'دار مساليت'. تميزت القبيلة بقوتها وتنظيمها العسكري وحفاظها على استقلال سلطنتها ضد الهجمات الاستعمارية الفرنسية والبريطانية في بدايات القرن العشرين، حيث خاضوا معارك بطولية شهيرة مثل معركة دروتي.",
                    historyEn = "An ancient group inhabiting West Darfur, historically known as 'Dar Masalit'. Renowned for their fierce independence and organized sultanate, they valiantly resisted French and British colonial expansions in the early 20th century, winning heroic battles like Deroti.",
                    locationsAr = "ولاية غرب دارفور (الجنينة، فوربرنقا، ومستري).",
                    locationsEn = "West Darfur State (El Geneina, Forebaranga, Misterei).",
                    traditionsAr = "يعمل المساليت بالزراعة المطرية وتشتهر مناطقهم بإنتاج الدخن والذرة والسمسم. يشتهرون برقصاتهم الحماسية الجماعية مثل رقصة 'الحسّك والفرنقب'، ونظام تكافل اجتماعي قوي للغاية يساند بعضهم البعض في فترات الحصاد والبناء.",
                    traditionsEn = "Engaged in rain-fed agriculture producing millet, sorghum, and sesame. Famous for enthusiastic collective dances like 'Hassak' and 'Firangab', and an incredibly strong social solidarity system that supports community members during harvests.",
                    languagesAr = "لغة المساليت المحلية الجميلة، إلى جانب اللغة العربية كلغة تواصل سائدة.",
                    languagesEn = "The indigenous Masalit language, alongside Arabic as the dominant medium."
                )
            )
        }
    }

    private class AppDatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    database.tribeDao().insertAll(getInitialTribes())
                }
            }
        }
    }
}
