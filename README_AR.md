# Grandmaster Chess - تطبيق الشطرنج المتكامل

تم ربط جميع ملفات المشروع بالكامل:
- `StockfishEngine.kt`: إدارة محرك Stockfish عبر بروتوكول UCI.
- `ChessLogic.kt`: الرقعة التفاعلية، قوانين الحركة، FEN، مكتبة الافتتاحيات والدفاعات، الدروس، الألغاز والنهايات، واستيراد مباريات Chess.com.
- `MainActivity.kt`: الواجهة الكاملة المربوطة بالمحرك وساعة اللعب وجميع الأقسام.

## لتفعيل محرك Stockfish الفعلي:
ضع ملف Stockfish التنفيذي المتوافق مع معمارية جهازك (`arm64-v8a`) باسم `libstockfish.so` داخل `app/src/main/jniLibs/arm64-v8a/` أو انسخه إلى `filesDir/stockfish`.
