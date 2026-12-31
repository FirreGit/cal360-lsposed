package uz.custom.cal360

import android.widget.TextView
import de.robv.android.xposed.IXposedHookLoadPackage
import de.robv.android.xposed.XC_MethodHook
import de.robv.android.xposed.XposedBridge
import de.robv.android.xposed.XposedHelpers
import de.robv.android.xposed.callbacks.XC_LoadPackage

class MainHook : IXposedHookLoadPackage {
    override fun handleLoadPackage(lpparam: XC_LoadPackage.LoadPackageParam) {
        if (lpparam.packageName != "com.android.systemui") return

        try {
            val dateViewClass = XposedHelpers.findClass(
                "com.android.systemui.statusbar.policy.DateView",
                lpparam.classLoader
            )

            XposedHelpers.findAndHookMethod(
                TextView::class.java,
                "setText",
                CharSequence::class.java,
                TextView.BufferType::class.java,
                object : XC_MethodHook() {
                    override fun beforeHookedMethod(param: MethodHookParam) {
                        try {
                            if (dateViewClass.isInstance(param.thisObject)) {
                                param.args[0] = Calendar360.format(compact = true)
                            }
                        } catch (t: Throwable) {
                            XposedBridge.log("Cal360 hook error: ${t.message}")
                        }
                    }
                }
            )
        } catch (t: Throwable) {
            XposedBridge.log("Cal360 init skipped: ${t.message}")
        }
    }
}
