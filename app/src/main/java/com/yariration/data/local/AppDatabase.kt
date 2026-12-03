package com.yariration.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.yariration.data.local.dao.*
import com.yariration.data.local.entities.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        Ingredient::class,
        AnimalInfo::class,
        NutritionalRequirement::class,
        Ration::class,
        RationIngredient::class,
        PriceHistory::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    
    abstract fun ingredientDao(): IngredientDao
    abstract fun animalInfoDao(): AnimalInfoDao
    abstract fun nutritionalRequirementDao(): NutritionalRequirementDao
    abstract fun rationDao(): RationDao
    abstract fun rationIngredientDao(): RationIngredientDao
    abstract fun priceHistoryDao(): PriceHistoryDao
    
    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null
        
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "yari_ration_database"
                )
                    .addCallback(object : RoomDatabase.Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            // پر کردن داده‌های اولیه
                            INSTANCE?.let { database ->
                                CoroutineScope(Dispatchers.IO).launch {
                                    populateDatabase(database)
                                }
                            }
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }
        
        private suspend fun populateDatabase(database: AppDatabase) {
            val ingredientDao = database.ingredientDao()
            val requirementDao = database.nutritionalRequirementDao()
            
            // وارد کردن مواد اولیه پیش‌فرض
            ingredientDao.insertIngredients(getDefaultIngredients())
            
            // وارد کردن استانداردهای تغذیه‌ای پیش‌فرض
            requirementDao.insertRequirements(getDefaultNutritionalRequirements())
        }
        
        private fun getDefaultIngredients(): List<Ingredient> {
            return listOf(
                // غلات
                Ingredient(
                    name = "ذرت",
                    nameEn = "Corn",
                    category = "غلات",
                    dryMatter = 86.0,
                    crudeProtein = 8.5,
                    metabolizableEnergy = 3350.0,
                    netEnergy = 2.18,
                    crudeFat = 3.8,
                    crudeFiber = 2.2,
                    ndf = 9.5,
                    adf = 2.8,
                    calcium = 0.02,
                    phosphorus = 0.28,
                    lysine = 0.26,
                    methionine = 0.18,
                    pricePerKg = 15000.0,
                    basisType = "DM"
                ),
                Ingredient(
                    name = "جو",
                    nameEn = "Barley",
                    category = "غلات",
                    dryMatter = 88.0,
                    crudeProtein = 11.5,
                    metabolizableEnergy = 2800.0,
                    netEnergy = 1.95,
                    crudeFat = 2.0,
                    crudeFiber = 5.0,
                    ndf = 18.0,
                    adf = 6.0,
                    calcium = 0.05,
                    phosphorus = 0.35,
                    lysine = 0.38,
                    methionine = 0.18,
                    pricePerKg = 13000.0,
                    basisType = "DM"
                ),
                Ingredient(
                    name = "گندم",
                    nameEn = "Wheat",
                    category = "غلات",
                    dryMatter = 88.0,
                    crudeProtein = 12.5,
                    metabolizableEnergy = 3200.0,
                    netEnergy = 2.10,
                    crudeFat = 2.0,
                    crudeFiber = 2.5,
                    ndf = 11.0,
                    adf = 3.5,
                    calcium = 0.04,
                    phosphorus = 0.38,
                    lysine = 0.35,
                    methionine = 0.20,
                    pricePerKg = 14000.0,
                    basisType = "DM"
                ),
                
                // سبوس‌ها
                Ingredient(
                    name = "سبوس گندم",
                    nameEn = "Wheat Bran",
                    category = "سبوس",
                    dryMatter = 88.0,
                    crudeProtein = 15.5,
                    metabolizableEnergy = 2050.0,
                    netEnergy = 1.52,
                    crudeFat = 4.0,
                    crudeFiber = 10.0,
                    ndf = 42.0,
                    adf = 12.0,
                    calcium = 0.13,
                    phosphorus = 1.15,
                    lysine = 0.60,
                    methionine = 0.21,
                    pricePerKg = 10000.0,
                    maxPercent = 30.0,
                    basisType = "DM"
                ),
                Ingredient(
                    name = "سبوس برنج",
                    nameEn = "Rice Bran",
                    category = "سبوس",
                    dryMatter = 90.0,
                    crudeProtein = 13.0,
                    metabolizableEnergy = 2650.0,
                    netEnergy = 1.85,
                    crudeFat = 15.0,
                    crudeFiber = 11.0,
                    ndf = 25.0,
                    adf = 13.0,
                    calcium = 0.07,
                    phosphorus = 1.80,
                    lysine = 0.60,
                    methionine = 0.25,
                    pricePerKg = 12000.0,
                    maxPercent = 25.0,
                    basisType = "DM"
                ),
                
                // منابع پروتئینی
                Ingredient(
                    name = "کنجاله سویا",
                    nameEn = "Soybean Meal",
                    category = "پروتئین",
                    dryMatter = 88.0,
                    crudeProtein = 44.0,
                    metabolizableEnergy = 2230.0,
                    netEnergy = 1.70,
                    crudeFat = 1.0,
                    crudeFiber = 7.0,
                    ndf = 15.0,
                    adf = 9.0,
                    calcium = 0.29,
                    phosphorus = 0.65,
                    lysine = 2.69,
                    methionine = 0.62,
                    pricePerKg = 32000.0,
                    basisType = "DM"
                ),
                Ingredient(
                    name = "کنجاله کلزا",
                    nameEn = "Canola Meal",
                    category = "پروتئین",
                    dryMatter = 88.0,
                    crudeProtein = 36.0,
                    metabolizableEnergy = 1900.0,
                    netEnergy = 1.45,
                    crudeFat = 3.5,
                    crudeFiber = 12.0,
                    ndf = 28.0,
                    adf = 18.0,
                    calcium = 0.65,
                    phosphorus = 1.00,
                    lysine = 1.98,
                    methionine = 0.75,
                    pricePerKg = 24000.0,
                    maxPercent = 15.0,
                    basisType = "DM"
                ),
                Ingredient(
                    name = "پودر گوشت مرغی",
                    nameEn = "Poultry Meal",
                    category = "پروتئین",
                    dryMatter = 92.0,
                    crudeProtein = 60.0,
                    metabolizableEnergy = 2800.0,
                    crudeFat = 12.0,
                    calcium = 3.50,
                    phosphorus = 2.00,
                    lysine = 3.20,
                    methionine = 1.10,
                    pricePerKg = 45000.0,
                    maxPercent = 5.0,
                    suitableForCattle = false,
                    suitableForSheep = false,
                    safetyWarnings = "فقط برای طیور مجاز است. استفاده در نشخوارکنندگان ممنوع.",
                    basisType = "DM"
                ),
                Ingredient(
                    name = "پنبه‌دانه",
                    nameEn = "Cottonseed",
                    category = "پروتئین",
                    dryMatter = 90.0,
                    crudeProtein = 23.0,
                    metabolizableEnergy = 3300.0,
                    netEnergy = 2.15,
                    crudeFat = 20.0,
                    crudeFiber = 24.0,
                    ndf = 46.0,
                    adf = 32.0,
                    calcium = 0.17,
                    phosphorus = 0.68,
                    lysine = 0.95,
                    methionine = 0.32,
                    pricePerKg = 18000.0,
                    maxPercent = 15.0,
                    safetyWarnings = "حاوی گوسیپول. مصرف بیش از حد در نشخوارکنندگان محدودیت دارد.",
                    basisType = "DM"
                ),
                Ingredient(
                    name = "اوره آهسته‌رهش",
                    nameEn = "Slow Release Urea",
                    category = "پروتئین",
                    dryMatter = 99.0,
                    crudeProtein = 281.0, // معادل پروتئینی
                    pricePerKg = 35000.0,
                    maxPercent = 1.5,
                    suitableForCattle = true,
                    suitableForSheep = true,
                    suitableForGoat = true,
                    suitableForHorse = false,
                    suitableForRabbit = false,
                    suitableForPoultry = false,
                    safetyWarnings = "فقط برای نشخوارکنندگان. حداکثر 1-1.5% از جیره. نباید با آب مخلوط شود. استفاده برای اسب، خرگوش و طیور کاملاً ممنوع است.",
                    basisType = "AF"
                ),
                
                // مواد معدنی
                Ingredient(
                    name = "دی‌کلسیم فسفات",
                    nameEn = "Dicalcium Phosphate",
                    category = "معدنی",
                    dryMatter = 96.0,
                    calcium = 23.0,
                    phosphorus = 18.5,
                    pricePerKg = 55000.0,
                    maxPercent = 3.0,
                    basisType = "AF"
                ),
                Ingredient(
                    name = "کربنات کلسیم",
                    nameEn = "Calcium Carbonate",
                    category = "معدنی",
                    dryMatter = 99.0,
                    calcium = 38.0,
                    pricePerKg = 8000.0,
                    maxPercent = 3.0,
                    basisType = "AF"
                ),
                Ingredient(
                    name = "پودر صدف",
                    nameEn = "Oyster Shell",
                    category = "معدنی",
                    dryMatter = 98.0,
                    calcium = 36.0,
                    pricePerKg = 7000.0,
                    maxPercent = 8.0,
                    suitableForPoultry = true,
                    basisType = "AF"
                ),
                Ingredient(
                    name = "نمک",
                    nameEn = "Salt",
                    category = "معدنی",
                    dryMatter = 99.0,
                    sodium = 39.0,
                    pricePerKg = 5000.0,
                    minPercent = 0.3,
                    maxPercent = 1.0,
                    safetyWarnings = "حداکثر 0.5-1% از جیره. مصرف بیش از حد سمی است.",
                    basisType = "AF"
                ),
                Ingredient(
                    name = "اکسید منیزیم",
                    nameEn = "Magnesium Oxide",
                    category = "معدنی",
                    dryMatter = 98.0,
                    magnesium = 54.0,
                    pricePerKg = 25000.0,
                    maxPercent = 1.0,
                    basisType = "AF"
                ),
                
                // افزودنی‌ها
                Ingredient(
                    name = "لیزین",
                    nameEn = "Lysine",
                    category = "افزودنی",
                    dryMatter = 99.0,
                    lysine = 78.0,
                    pricePerKg = 120000.0,
                    maxPercent = 0.5,
                    basisType = "AF"
                ),
                Ingredient(
                    name = "متیونین",
                    nameEn = "Methionine",
                    category = "افزودنی",
                    dryMatter = 99.0,
                    methionine = 99.0,
                    pricePerKg = 180000.0,
                    maxPercent = 0.3,
                    basisType = "AF"
                ),
                Ingredient(
                    name = "فیتاز",
                    nameEn = "Phytase",
                    category = "افزودنی",
                    dryMatter = 95.0,
                    pricePerKg = 500000.0,
                    maxPercent = 0.05,
                    notes = "آنزیم بهبود جذب فسفر",
                    basisType = "AF"
                ),
                Ingredient(
                    name = "توکسین‌بایندر",
                    nameEn = "Toxin Binder",
                    category = "افزودنی",
                    dryMatter = 95.0,
                    pricePerKg = 85000.0,
                    minPercent = 0.1,
                    maxPercent = 0.5,
                    notes = "جاذب سموم قارچی",
                    basisType = "AF"
                ),
                Ingredient(
                    name = "بنتونیت",
                    nameEn = "Bentonite",
                    category = "افزودنی",
                    dryMatter = 90.0,
                    pricePerKg = 12000.0,
                    maxPercent = 2.0,
                    notes = "ماده پیوند دهنده و جاذب",
                    basisType = "AF"
                ),
                Ingredient(
                    name = "مکمل معدنی ویتامینی گاو شیری",
                    nameEn = "Dairy Cattle Premix",
                    category = "مکمل",
                    dryMatter = 95.0,
                    pricePerKg = 150000.0,
                    minPercent = 0.5,
                    maxPercent = 2.0,
                    suitableForCattle = true,
                    suitableForSheep = false,
                    suitableForGoat = false,
                    suitableForPoultry = false,
                    notes = "مکمل اختصاصی گاو شیری شامل ویتامین‌ها و عناصر کمیاب",
                    basisType = "AF"
                ),
                Ingredient(
                    name = "مکمل معدنی ویتامینی دام پرواری",
                    nameEn = "Beef Cattle Premix",
                    category = "مکمل",
                    dryMatter = 95.0,
                    pricePerKg = 120000.0,
                    minPercent = 0.5,
                    maxPercent = 1.5,
                    suitableForCattle = true,
                    suitableForSheep = true,
                    suitableForGoat = true,
                    suitableForPoultry = false,
                    notes = "مکمل برای دام پرواری",
                    basisType = "AF"
                )
            )
        }
        
        private fun getDefaultNutritionalRequirements(): List<NutritionalRequirement> {
            return listOf(
                // گاو شیری هلشتاین
                NutritionalRequirement(
                    animalType = "cattle",
                    breed = "هلشتاین",
                    productionStage = "شیری",
                    minWeight = 500.0,
                    maxWeight = 700.0,
                    minProduction = 25.0,
                    maxProduction = 35.0,
                    neRequirement = 32.0,
                    cpRequirement = 2800.0,
                    minCpPercent = 16.0,
                    maxCpPercent = 18.0,
                    minNdfPercent = 28.0,
                    maxNdfPercent = 35.0,
                    minCaPercent = 0.70,
                    maxCaPercent = 1.0,
                    minPPercent = 0.40,
                    maxPPercent = 0.50,
                    caToP_MinRatio = 1.2,
                    caToP_MaxRatio = 2.0,
                    minForagePercent = 40.0,
                    maxForagePercent = 60.0,
                    source = "NRC 2001",
                    notes = "گاو شیری با تولید متوسط"
                ),
                NutritionalRequirement(
                    animalType = "cattle",
                    breed = "هلشتاین",
                    productionStage = "پرواری",
                    minWeight = 200.0,
                    maxWeight = 400.0,
                    neRequirement = 12.0,
                    cpRequirement = 1200.0,
                    minCpPercent = 12.0,
                    maxCpPercent = 14.0,
                    minNdfPercent = 20.0,
                    maxNdfPercent = 30.0,
                    minCaPercent = 0.40,
                    maxCaPercent = 0.70,
                    minPPercent = 0.25,
                    maxPPercent = 0.40,
                    source = "NRC 2016",
                    notes = "گاو پرواری مرحله رشد"
                ),
                
                // گوسفند
                NutritionalRequirement(
                    animalType = "sheep",
                    breed = "مختلف",
                    productionStage = "پرواری",
                    minWeight = 20.0,
                    maxWeight = 50.0,
                    meRequirement = 2200.0,
                    cpRequirement = 180.0,
                    minCpPercent = 14.0,
                    maxCpPercent = 16.0,
                    minCaPercent = 0.40,
                    maxCaPercent = 0.80,
                    minPPercent = 0.25,
                    maxPPercent = 0.40,
                    source = "NRC 2007",
                    notes = "بره پرواری"
                ),
                NutritionalRequirement(
                    animalType = "sheep",
                    breed = "مختلف",
                    productionStage = "میش شیرده",
                    minWeight = 50.0,
                    maxWeight = 80.0,
                    meRequirement = 3000.0,
                    cpRequirement = 300.0,
                    minCpPercent = 16.0,
                    maxCpPercent = 18.0,
                    minCaPercent = 0.50,
                    maxCaPercent = 1.0,
                    minPPercent = 0.35,
                    maxPPercent = 0.50,
                    source = "NRC 2007",
                    notes = "میش شیرده"
                ),
                
                // مرغ تخم‌گذار
                NutritionalRequirement(
                    animalType = "chicken",
                    breed = "تخم‌گذار",
                    productionStage = "تولید",
                    minWeight = 1.6,
                    maxWeight = 2.0,
                    minProduction = 80.0,
                    maxProduction = 95.0,
                    meRequirement = 2850.0,
                    minMeConcentration = 2750.0,
                    maxMeConcentration = 2900.0,
                    minCpPercent = 16.0,
                    maxCpPercent = 18.0,
                    minCaPercent = 3.5,
                    maxCaPercent = 4.5,
                    minPPercent = 0.32,
                    maxPPercent = 0.45,
                    lysineRequirement = 0.75,
                    methionineRequirement = 0.38,
                    source = "Hy-Line",
                    notes = "مرغ تخم‌گذار در اوج تولید"
                ),
                NutritionalRequirement(
                    animalType = "chicken",
                    breed = "تخم‌گذار",
                    productionStage = "پولت",
                    minWeight = 0.5,
                    maxWeight = 1.5,
                    meRequirement = 2900.0,
                    minCpPercent = 18.0,
                    maxCpPercent = 20.0,
                    minCaPercent = 0.9,
                    maxCaPercent = 1.2,
                    minPPercent = 0.40,
                    maxPPercent = 0.50,
                    lysineRequirement = 0.85,
                    methionineRequirement = 0.40,
                    source = "Hy-Line",
                    notes = "مرغ پولت در حال رشد"
                ),
                
                // مرغ گوشتی راس
                NutritionalRequirement(
                    animalType = "chicken",
                    breed = "راس گوشتی",
                    productionStage = "استارتر",
                    minWeight = 0.0,
                    maxWeight = 0.6,
                    meRequirement = 3000.0,
                    minCpPercent = 21.0,
                    maxCpPercent = 23.0,
                    minCaPercent = 0.90,
                    maxCaPercent = 1.1,
                    minPPercent = 0.45,
                    maxPPercent = 0.55,
                    lysineRequirement = 1.26,
                    methionineRequirement = 0.50,
                    source = "Ross 308",
                    notes = "جوجه گوشتی 0-10 روز"
                ),
                NutritionalRequirement(
                    animalType = "chicken",
                    breed = "راس گوشتی",
                    productionStage = "رشد",
                    minWeight = 0.6,
                    maxWeight = 1.5,
                    meRequirement = 3100.0,
                    minCpPercent = 19.0,
                    maxCpPercent = 21.0,
                    minCaPercent = 0.84,
                    maxCaPercent = 1.0,
                    minPPercent = 0.42,
                    maxPPercent = 0.50,
                    lysineRequirement = 1.16,
                    methionineRequirement = 0.46,
                    source = "Ross 308",
                    notes = "جوجه گوشتی 11-24 روز"
                ),
                NutritionalRequirement(
                    animalType = "chicken",
                    breed = "راس گوشتی",
                    productionStage = "پایانی",
                    minWeight = 1.5,
                    maxWeight = 2.8,
                    meRequirement = 3150.0,
                    minCpPercent = 18.0,
                    maxCpPercent = 20.0,
                    minCaPercent = 0.76,
                    maxCaPercent = 0.90,
                    minPPercent = 0.38,
                    maxPPercent = 0.45,
                    lysineRequirement = 1.05,
                    methionineRequirement = 0.42,
                    source = "Ross 308",
                    notes = "جوجه گوشتی 25-42 روز"
                )
            )
        }
    }
}
