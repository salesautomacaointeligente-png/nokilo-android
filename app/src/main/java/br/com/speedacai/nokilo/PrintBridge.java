package br.com.speedacai.nokilo;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.webkit.JavascriptInterface;
import android.widget.Toast;

import java.lang.reflect.Method;

public class PrintBridge {

    private final Context context;

    public PrintBridge(Context context) {
        this.context = context;
    }

    @JavascriptInterface
    public void print(String texto) {
        // Tenta imprimir usando a API do dispositivo Stone/Gertec GPOS730
        boolean imprimiu = false;

        // Tentativa 1: Gertec GEDI (API nativa do GPOS730)
        try {
            Class<?> gediClass    = Class.forName("br.com.gertec.gedi.GEDI");
            Object   gedi         = gediClass.getMethod("getInstance").invoke(null);
            Object   prt          = gediClass.getMethod("getPRT").invoke(gedi);
            Class<?> prtClass     = prt.getClass().getInterfaces()[0];

            prtClass.getMethod("PRT_Open").invoke(prt);
            prtClass.getMethod("PRT_PrintText", String.class).invoke(prt, texto);
            prtClass.getMethod("PRT_PrintFeedLines", int.class).invoke(prt, 4);
            prtClass.getMethod("PRT_Close").invoke(prt);

            imprimiu = true;
        } catch (Exception ignored) {}

        // Tentativa 2: Stone Smart POS SDK
        if (!imprimiu) {
            try {
                Class<?> cls    = Class.forName("br.com.stone.posandroid.hal.api.printer.PosPrinterHelper");
                Method   create = cls.getMethod("create", Context.class);
                Object   printer = create.invoke(null, context);
                cls.getMethod("printText", String.class).invoke(printer, texto);
                imprimiu = true;
            } catch (Exception ignored) {}
        }

        // Tentativa 3: Gertec API alternativa (alguns firmwares)
        if (!imprimiu) {
            try {
                Class<?> cls      = Class.forName("br.com.gertec.printer.Printer");
                Object   instance = cls.getMethod("getInstance", Context.class).invoke(null, context);
                cls.getMethod("printText", String.class).invoke(instance, texto);
                imprimiu = true;
            } catch (Exception ignored) {}
        }

        final boolean ok = imprimiu;
        new Handler(Looper.getMainLooper()).post(() ->
            Toast.makeText(context,
                ok ? "Impressao enviada!" : "Impressora nao encontrada",
                Toast.LENGTH_SHORT).show()
        );
    }
}
