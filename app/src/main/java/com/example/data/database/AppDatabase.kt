package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.dao.TOEICDao
import com.example.data.model.Question
import com.example.data.model.ExamAttempt
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [Question::class, ExamAttempt::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun toeicDao(): TOEICDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "toeic_mentor_database"
                )
                .addCallback(DatabaseCallback(scope))
                .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback(
            private val scope: CoroutineScope
        ) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    scope.launch(Dispatchers.IO) {
                        seedDatabase(database.toeicDao())
                    }
                }
            }

            override fun onOpen(db: SupportSQLiteDatabase) {
                super.onOpen(db)
                // Safety check to ensure questions exist
                INSTANCE?.let { database ->
                    scope.launch(Dispatchers.IO) {
                        val dao = database.toeicDao()
                        // If by some chance db was created but empty, populate it
                        seedIfEmpty(dao)
                    }
                }
            }

            private suspend fun seedIfEmpty(dao: TOEICDao) {
                // Check if empty
                // Note: We can't query Flow in a suspend blocking way directly, 
                // but we can query by getting lists from non-flow or simple query or we check via database size.
                // We'll write a small check. Since dao doesn't have a direct count, we can do list of easy questions.
                val existing = dao.getQuestionsByDifficulty("EASY")
                if (existing.isEmpty()) {
                    seedDatabase(dao)
                }
            }

            private suspend fun seedDatabase(dao: TOEICDao) {
                val seedQuestions = listOf(
                    Question(
                        part = "Reading Part 5: Incomplete Sentences",
                        difficulty = "EASY",
                        category = "Prepositions",
                        text = "The new software update will be installed on all company computers _______ the end of the day on Friday.",
                        optionA = "by",
                        optionB = "until",
                        optionC = "at",
                        optionD = "in",
                        correctAnswer = "A",
                        explanation = "ใช้ 'by' เพื่อบอกกำหนดเวลาส่งมอบงาน หรือวันสิ้นสุดของการกระทำ (แปลว่า 'ไม่เกิน' หรือ 'ภายในช่วงเวลา') ในกรณีนี้ติดตั้งเสร็จไม่เกินสิ้นวันวันศุกร์ ส่วน 'until' จะเน้นพฤติกรรมหรือสถานะที่ทำดำเนินต่อเนื่องไปจนถึงจุดเวลาหนึ่ง"
                    ),
                    Question(
                        part = "Reading Part 5: Incomplete Sentences",
                        difficulty = "EASY",
                        category = "Grammar",
                        text = "The marketing department is responsible _______ organizing the annual conference.",
                        optionA = "with",
                        optionB = "for",
                        optionC = "to",
                        optionD = "about",
                        correctAnswer = "B",
                        explanation = "ในทางไวยากรณ์ คำว่า 'responsible' จะต้องใช้คู่กับบุพบท 'for' เสมอ (responsible for + Noun/V-ing) แปลว่า มีหน้าที่รับผิดชอบในเรื่องของการจัดงานสัมมนาประจำปี"
                    ),
                    Question(
                        part = "Reading Part 5: Incomplete Sentences",
                        difficulty = "MEDIUM",
                        category = "Pronouns",
                        text = "Mr. Henderson praised the project team members for _______ outstanding collaboration during the crisis.",
                        optionA = "they",
                        optionB = "them",
                        optionC = "their",
                        optionD = "themselves",
                        correctAnswer = "C",
                        explanation = "ช่องว่างอยู่หน้ากลุ่มคำนาม 'outstanding collaboration' (การทำงานร่วมกันอย่างยอดเยี่ยม) จึงต้องการคำคุณศัพท์แสดงความเป็นเจ้าของ (Possessive Adjective) ซึ่งก็คือ 'their' (ของพวกเขา) เพื่อขยายคำนามนั้น"
                    ),
                    Question(
                        part = "Reading Part 5: Incomplete Sentences",
                        difficulty = "MEDIUM",
                        category = "Conjunctions",
                        text = "_______ the heavy rain caused severe delays, the delivery arrived before the scheduled deadline.",
                        optionA = "Although",
                        optionB = "Despite",
                        optionC = "Because",
                        optionD = "However",
                        correctAnswer = "A",
                        explanation = "ประโยคหน้าช่องว่างระบุปัญหา 'ฝนตกหนักดีเลย์' ส่วนประโยคหลักระบุ 'ส่งของทันกำหนด' ซึ่งขัดแย้งกัน โครงสร้างหลังช่องว่างเป็นอนุประโยคที่สมบูรณ์ (S + V) จึงต้องการ Conjunction ขัดแย้ง คือ 'Although' ส่วน 'Despite' เป็นบุพบทต้องการนาม และ 'However' มักขึ้นต้นประโยคใหม่"
                    ),
                    Question(
                        part = "Reading Part 5: Incomplete Sentences",
                        difficulty = "HARD",
                        category = "Vocabulary",
                        text = "The board of directors approved the merger because it would _______ provide access to new Asian markets.",
                        optionA = "marginally",
                        optionB = "mutually",
                        optionC = "strategically",
                        optionD = "temporarily",
                        correctAnswer = "C",
                        explanation = "คำศัพท์ที่เหมาะสมกับบริบทการตัดสินใจของบอร์ดบริหารคือ 'strategically' (ในทางยุทธศาสตร์ / อย่างมีกลยุทธ์) เพื่อสื่อว่าการควบรวมกิจการช่วยเปิดโอกาสและช่องทางเชิงกลยุทธ์ในตลาดเอเชียอย่างถาวรและมีแบบแผน"
                    ),
                    Question(
                        part = "Reading Part 5: Incomplete Sentences",
                        difficulty = "HARD",
                        category = "Grammar",
                        text = "Had the company received the feedback earlier, they _______ the product design accordingly.",
                        optionA = "modified",
                        optionB = "would modify",
                        optionC = "had modified",
                        optionD = "would have modified",
                        correctAnswer = "D",
                        explanation = "โครงสร้างนี้คือ Third Conditional (เงื่อนไขสมมติในอดีตแบบลดรูปและกลับประธานกริยา: Had + Subject + V3 แทน If the company had received...) ดังนั้นประโยคหลักตามเงื่อนไขนี้จึงต้องใช้โครงสร้าง 'Subject + would have + V3' ซึ่งก็คือ 'would have modified'"
                    ),
                    Question(
                        part = "Reading Part 5: Incomplete Sentences",
                        difficulty = "MEDIUM",
                        category = "Prepositions",
                        text = "All employees must submit their travel expenses _______ ten business days of returning from a trip.",
                        optionA = "within",
                        optionB = "among",
                        optionC = "between",
                        optionD = "through",
                        correctAnswer = "A",
                        explanation = "'within' แปลว่า 'ภายในขอบเขตของเวลา' ในประโยคหมายถึง ต้องส่งรายงานค่าใช้จ่ายเดินทาง 'ภายใน 10 วันทำการ' นับจากวันที่เดินทางกลับ"
                    ),
                    Question(
                        part = "Reading Part 5: Incomplete Sentences",
                        difficulty = "EASY",
                        category = "Vocabulary",
                        text = "Please review the revised contract carefully before _______ it.",
                        optionA = "sign",
                        optionB = "signing",
                        optionC = "signed",
                        optionD = "signature",
                        correctAnswer = "B",
                        explanation = "ตามหลังคำเชื่อม/บุพบท 'before' หากไม่มีประธานใหม่มารองรับ จะต้องใช้รูป Gerund (กริยาเติม -ing) ในฐานะคำนาม ทำหน้าที่บอกช่วงเวลาก่อนการทำการลงนาม 'before signing'"
                    ),
                    Question(
                        part = "Reading Part 5: Incomplete Sentences",
                        difficulty = "EASY",
                        category = "Pronouns",
                        text = "The supervisor told us to complete the assigned tasks by _______ if we have any questions.",
                        optionA = "we",
                        optionB = "us",
                        optionC = "our",
                        optionD = "ourselves",
                        correctAnswer = "D",
                        explanation = "โครงสร้างสำนวน 'by + Reflexive Pronoun' แปลว่า 'ด้วยตนเอง' ในที่นี้ประธานและกรรมสอดคล้องกับพวกเรา 'us' ดังนั้นต้องใช้ 'by ourselves' (ด้วยตัวเองของพวกเรา)"
                    ),
                    Question(
                        part = "Reading Part 5: Incomplete Sentences",
                        difficulty = "MEDIUM",
                        category = "Grammar",
                        text = "The new production plant is expected to be fully _______ by the beginning of next quarter.",
                        optionA = "operate",
                        optionB = "operator",
                        optionC = "operational",
                        optionD = "operationally",
                        correctAnswer = "C",
                        explanation = "หลัง Linking Verb 'to be' ขยายโดยคำกริยาวิเศษณ์ 'fully' ต้องการคำคุณศัพท์ (Adjective) เพื่อแสดงลักษณะและสถานะของโรงงาน จึงใช้ 'operational' แปลว่า พร้อมดำเนินการ/พร้อมปฏิบัติงาน"
                    ),
                    Question(
                        part = "Reading Part 5: Incomplete Sentences",
                        difficulty = "HARD",
                        category = "Conjunctions",
                        text = "The office renovation will proceed as planned, _______ there is a major budget constraint.",
                        optionA = "unless",
                        optionB = "provided that",
                        optionC = "as if",
                        optionD = "as long as",
                        correctAnswer = "A",
                        explanation = "คำเชื่อมเงื่อนไขแบบยกเว้น 'unless' แปลว่า 'เว้นแต่ว่า / ถ้าหากไม่' สื่อความว่าการปรับปรุงสำนักงานจะดำเนินต่อไปตามแผน 'เว้นแต่ว่า' จะมีข้อจำกัดด้านงบประมาณก้อนใหญ่เกิดขึ้น"
                    ),
                    Question(
                        part = "Reading Part 5: Incomplete Sentences",
                        difficulty = "HARD",
                        category = "Vocabulary",
                        text = "We need to find a _______ candidate who possesses both technical expertise and strong leadership qualities.",
                        optionA = "complacent",
                        optionB = "meticulous",
                        optionC = "versatile",
                        optionD = "stagnant",
                        correctAnswer = "C",
                        explanation = "'versatile' (ที่มีความสามารถหลากหลาย/รอบด้าน) เป็นคุณศัพท์ที่สมบูรณ์แบบในการขยาย 'candidate' เพื่อสื่อความตามบริบทที่มีทั้งทักษะทางเทคนิคและความเป็นผู้นำสูง"
                    ),
                    Question(
                        part = "Reading Part 6: Text Completion",
                        difficulty = "EASY",
                        category = "Prepositions",
                        text = "[PASSAGE]\nNotice to All Building Residents:\nPlease be advised that the elevator in the West Wing will be closed for scheduled maintenance on Wednesday, Oct 12. The service is expected to take _______ 9:00 AM and 3:00 PM. We apologize for any inconvenience.\n\n[QUESTION]\nChoose the correct option to complete the passage blank.",
                        optionA = "among",
                        optionB = "between",
                        optionC = "through",
                        optionD = "from",
                        correctAnswer = "B",
                        explanation = "จากบริบทในประกาศ มีโครงสร้าง '_______ A and B' (9:00 AM และ 3:00 PM) ซึ่งบุพบทเดียวที่สอดคล้องกับโครงสร้างนี้คือ 'between' เพื่อสื่อความว่าการบำรุงรักษาจะมีขึ้นระหว่างเวลานี้"
                    ),
                    Question(
                        part = "Reading Part 6: Text Completion",
                        difficulty = "MEDIUM",
                        category = "Pronouns",
                        text = "[PASSAGE]\nMemo to Staff:\nWe are pleased to introduce our new Marketing Director, Sarah Jenkins. Sarah brings over fifteen years of international experience. She previously managed global campaigns at Apex Media. We are confident that _______ leadership will drive our digital sales.\n\n[QUESTION]\nChoose the option that best fits the blank.",
                        optionA = "her",
                        optionB = "hers",
                        optionC = "she",
                        optionD = "herself",
                        correctAnswer = "A",
                        explanation = "ช่องว่างวางหน้ากลุ่มคำนาม 'leadership' (ความเป็นผู้นำ) จึงต้องกรอกคำคุณศัพท์แสดงความเป็นเจ้าของ (Possessive Adjective) ซึ่งก็คือ 'her' เพื่อทำหน้าที่ขยายคำนามนั้นขยายความว่าเป็น 'ความเป็นผู้นำของเธอ'"
                    ),
                    Question(
                        part = "Reading Part 6: Text Completion",
                        difficulty = "HARD",
                        category = "Grammar",
                        text = "[PASSAGE]\nE-mail to Clients:\nThank you for your patience while we migrated to our new customer portal. The database is now fully online. Under no circumstances should you share your password. _______ you encounter any issues logging in, please contact our helpline immediately.\n\n[QUESTION]\nChoose the correct option to complete the blank.",
                        optionA = "If",
                        optionB = "Unless",
                        optionC = "Should",
                        optionD = "Provided",
                        correctAnswer = "C",
                        explanation = "นี่คือการใช้ประโยคเงื่อนไขแบบลดรูปและกลับสลับตำแหน่งประธานกริยา (Inversion of First Conditional): 'Should you encounter...' ซึ่งมีความหมายตรงกับ 'If you should encounter...' โดยสังเกตว่าหลังประธานมีกริยาช่อง 1 ตัวดั้งเดิม (encounter) ไม่ได้เติม s สอดคล้องกับ modal verb 'Should'"
                    ),
                    Question(
                        part = "Reading Part 7: Reading Comprehension",
                        difficulty = "EASY",
                        category = "Vocabulary",
                        text = "[PASSAGE]\n--- SALE ANNOUNCEMENT ---\nLakeside Electronics is celebrating its 10th anniversary with a massive storewide sale. This weekend only, enjoy up to 40% off on all smart TVs, soundbars, and home appliances. Doors open at 8:00 AM on Saturday. The first 50 customers will receive a free wireless earbud charger.\n\n[QUESTION]\nWhat special reward is offered to the first 50 customers?",
                        optionA = "A smart television",
                        optionB = "A free wireless earbud charger",
                        optionC = "A 40% discount coupon",
                        optionD = "A home appliance voucher",
                        correctAnswer = "B",
                        explanation = "ในประกาศระบุข้อความชัดเจนว่า 'The first 50 customers will receive a free wireless earbud charger.' ดังนั้น คำตอบจึงตรงตามตัวเลือก B ชัดเจน"
                    ),
                    Question(
                        part = "Reading Part 7: Reading Comprehension",
                        difficulty = "MEDIUM",
                        category = "Vocabulary",
                        text = "[PASSAGE]\nTo: customer.service@greenloop.com\nFrom: david.miller@webmail.com\nDate: June 14\nSubject: Order #829472 Inquiry\n\nDear Customer Support,\nI received my order yesterday, but unfortunately, the ceramic coffee mugs I ordered were damaged during shipping. Three of the five mugs had cracks. I would like to request a replacement for the damaged items. I have attached photos of the broken mugs and the outer box for your review.\n\nSincerely,\nDavid Miller\n\n[QUESTION]\nWhy did Mr. Miller contact customer support?",
                        optionA = "To cancel his entire order",
                        optionB = "To ask for a full refund",
                        optionC = "To report that some of his items arrived damaged",
                        optionD = "To inquire about new products",
                        correctAnswer = "C",
                        explanation = "ผู้ส่งจดหมายระบุว่า 'ceramic coffee mugs I ordered were damaged during shipping' และอยากขอเปลี่ยนชิ้นส่วนที่แตกหักเสียหาย 'request a replacement' ดังนั้นจุดประสงค์คือรายงานความเสียหาย"
                    ),
                    Question(
                        part = "Reading Part 7: Reading Comprehension",
                        difficulty = "HARD",
                        category = "Grammar",
                        text = "[PASSAGE]\n--- NOTICE ---\nIn response to rising environmental concerns, the city council has passed Directive 402, which mandates that all commercial properties exceeding 10,000 square feet must implement a certified organic waste recycling system by January 1. Non-compliance will result in progressive monthly fines, starting at $500. Property owners may apply for a one-time, three-month extension if they submit an engineering assessment detailing structural delays.\n\n[QUESTION]\nWhat can be inferred about property owners under Directive 402?",
                        optionA = "They must implement the system regardless of property size.",
                        optionB = "They can get an extension of three months under certain conditions.",
                        optionC = "They will be fined $500 immediately if they apply for an extension.",
                        optionD = "They do not need to provide any documentation for extensions.",
                        correctAnswer = "B",
                        explanation = "จากประกาศระบุชัดเจนว่า 'Property owners may apply for a one-time, three-month extension if they submit an engineering assessment detailing structural delays.' แปลว่าได้รับอนุญาตให้ขยายเวลา 3 เดือนหากส่งรายงานเอกสารผลประเมินตามที่กำหนด"
                    )
                )
                dao.insertQuestions(seedQuestions)
            }
        }
    }
}
