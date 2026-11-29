# リリースビルド（難読化・縮小）用のルールをここに追加します。
# 詳細: https://developer.android.com/build/shrink-code

# クラッシュ時のスタックトレースで行番号を残す
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
