from pathlib import Path
import sys, shutil
root = Path(sys.argv[1])
app = root / 'app_pojavlauncher'
src = Path(__file__).parent
manifest = app / 'src/main/AndroidManifest.xml'
s = manifest.read_text()
old = '''android:name=".TestStorageActivity"
            android:exported="true"'''
assert old in s, 'Upstream manifest changed'
s = s.replace(old, '''android:name=".TestStorageActivity"
            android:exported="false"''', 1)
intent = '''            <intent-filter>
                <action android:name="android.intent.action.MAIN" />

                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>'''
assert s.count(intent) == 1
s = s.replace(intent, '', 1)
s = s.replace('        <activity\n            android:name=".LauncherActivity"', '''        <activity android:name=".BlockRushActivity" android:exported="true" android:screenOrientation="portrait">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
        <activity
            android:name=".LauncherActivity"''', 1)
assert '.BlockRushActivity' in s
manifest.write_text(s)
gradle = app / 'build.gradle'
s = gradle.read_text()
assert 'applicationId "org.angelauramc.amethyst"' in s
s = s.replace('org.angelauramc.amethyst', 'io.blockrush.amethyst')
s = s.replace('Amethyst (Debug)', 'BlockRush Alpha 0.3')
gradle.write_text(s)
shutil.copyfile(src / 'BlockRushActivity.java', app / 'src/main/java/net/kdt/pojavlaunch/BlockRushActivity.java')
