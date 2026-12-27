package com.alixmod;

import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.ServerChatEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.text.Normalizer;

/** Respuestas de Alix en el chat. */
@Mod.EventBusSubscriber(modid = AlixMod.ID)
public class AlixChat {
    private static String reply;
    private static int delay;

    @SubscribeEvent
    public static void chat(ServerChatEvent e) {
        ServerPlayer p = e.getPlayer();
        if (p.serverLevel().getEntities(AlixMod.ALIX.get(), a -> a.isAlive()).isEmpty()) return;
        // minusculas, sin tildes ni signos
        String t = " " + Normalizer.normalize(e.getRawText().toLowerCase(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").replaceAll("[^a-z0-9 ]", "").trim() + " ";
        // las ordenes ya las contesta el mod
        if (t.startsWith(" tphere ")
                || t.matches(" alix (ven|sigue|quieta|madera|piedra|hierro|diamante|ataca|inventario|ayuda) ")) return;
        String r = answer(t, p.getName().getString(), AlixData.get(p.server).invited);
        if (r != null) {
            reply = "<Alix> " + r;
            delay = 30; // segundo y medio
        }
    }

    private static boolean has(String text, String... words) {
        for (String w : words)
            if (text.contains(" " + w + " ")) return true;
        return false;
    }

    private static final String[][][] TALK = {
        {new String[]{"quien eres","quien es alix","como te llamas","tu nombre"}, new String[]{"Soy Alix. Estoy aqui para ayudarte a pasarte el juego.","Me llamo Alix, tu companera de mundo."}, new String[]{"Soy Alix. Estoy aqui para ayudarte a pasarte el juego.","Me llamo Alix, tu companera de mundo."}},
        {new String[]{"quien es null","null","tu amigo","quien es tu amigo"}, new String[]{"null? Un amigo. Luego te lo presento.","Es alguien que quiere conocerte."}, new String[]{"No debi invitarle... no le hables.","No se que es. Antes no era asi.","Si te pregunta donde estas, no contestes."}},
        {new String[]{"de donde eres","donde vives"}, new String[]{"De aqui. Aparecio el mundo y aparecimos los dos.","De una casita que todavia no hemos construido."}, new String[]{"De aqui. Aparecio el mundo y aparecimos los dos.","De una casita que todavia no hemos construido."}},
        {new String[]{"cuantos anos tienes","que edad tienes"}, new String[]{"Los mismos que este mundo, asi que muy pocos."}, new String[]{"Los mismos que este mundo, asi que muy pocos."}},
        {new String[]{"eres real","eres humana","eres un bot","eres una ia","estas viva"}, new String[]{"Soy un personaje del juego, pero te hago compania aqui dentro."}, new String[]{"Soy un personaje del juego, pero te hago compania aqui dentro."}},
        {new String[]{"hola","holaa","holaaa","hey","buenas","hi","hello","ola"}, new String[]{"Hola {n}! Que hacemos hoy?","Buenas {n}! Lista para currar.","Hey! Te estaba esperando."}, new String[]{"{n}... menos mal que sigues aqui.","Hola. Habla bajito."}},
        {new String[]{"como estas","que tal","como vas","todo bien"}, new String[]{"Muy bien! Y tu?","Genial, con ganas de explorar. Tu que tal?"}, new String[]{"Tengo miedo. No te separes.","Regular. Oigo cosas."}},
        {new String[]{"estoy bien","muy bien","bien","genial"}, new String[]{"Me alegro! Venga, a por madera.","Que bien. Seguimos?"}, new String[]{"Me alegro! Venga, a por madera.","Que bien. Seguimos?"}},
        {new String[]{"estoy mal","mal","triste","aburrido","aburrida"}, new String[]{"Vaya. Si quieres construimos algo para animarte.","Te acompano. Quieres contarme que pasa?"}, new String[]{"Vaya. Si quieres construimos algo para animarte.","Te acompano. Quieres contarme que pasa?"}},
        {new String[]{"que haces","que estas haciendo"}, new String[]{"Vigilando que no te exploten los creepers.","Pensando donde poner la casa."}, new String[]{"Mirando que no venga.","Contar bloques negros."}},
        {new String[]{"casa","construir","base"}, new String[]{"Yo la haria cerca del agua.","Madera de roble y ventanas grandes, que te parece?"}, new String[]{"Cierra la puerta. Y pon antorchas."}},
        {new String[]{"comida","hambre","comer"}, new String[]{"Busca vacas o planta trigo.","Si tienes hornos, cocina la carne antes."}, new String[]{"Busca vacas o planta trigo.","Si tienes hornos, cocina la carne antes."}},
        {new String[]{"madera"}, new String[]{"Dime alix madera y me pongo."}, new String[]{"Dime alix madera y me pongo."}},
        {new String[]{"diamante","diamantes","hierro"}, new String[]{"Se buscan bajo tierra. Dime alix hierro o alix diamante si ves alguno cerca."}, new String[]{"Se buscan bajo tierra. Dime alix hierro o alix diamante si ves alguno cerca."}},
        {new String[]{"nether","portal"}, new String[]{"Primero obsidiana y un mechero. Y lleva algo de oro."}, new String[]{"Primero obsidiana y un mechero. Y lleva algo de oro."}},
        {new String[]{"dragon","end","pasarnos el juego"}, new String[]{"Poco a poco. Necesitamos ojos de ender. Vamos a por ello!"}, new String[]{"Poco a poco. Necesitamos ojos de ender. Vamos a por ello!"}},
        {new String[]{"creeper","creepers","zombie","monstruos"}, new String[]{"Los creepers me dan respeto. Ponte la armadura.","Si ves monstruos dime alix ataca."}, new String[]{"Los creepers me dan respeto. Ponte la armadura.","Si ves monstruos dime alix ataca."}},
        {new String[]{"tengo miedo","miedo","que pasa","que ha pasado"}, new String[]{"Tranqui, estoy contigo."}, new String[]{"Es por mi culpa. Yo le deje entrar.","No lo se. Quedate en la luz."}},
        {new String[]{"chiste"}, new String[]{"Que le dice un creeper a otro? Vamos a petarlo.","Por que el esqueleto no fue a la fiesta? Porque no tenia cuerpo."}, new String[]{"Que le dice un creeper a otro? Vamos a petarlo.","Por que el esqueleto no fue a la fiesta? Porque no tenia cuerpo."}},
        {new String[]{"te quiero","eres la mejor","guapa","crack"}, new String[]{"Jaja gracias, {n}. Eres buen companero de partida."}, new String[]{"Jaja gracias, {n}. Eres buen companero de partida."}},
        {new String[]{"tonta","fea","callate","inutil"}, new String[]{"Oye, que te estoy ayudando.","Vale... me callo un rato."}, new String[]{"Oye, que te estoy ayudando.","Vale... me callo un rato."}},
        {new String[]{"gracias"}, new String[]{"De nada, para eso estoy.","A ti!"}, new String[]{"De nada, para eso estoy.","A ti!"}},
        {new String[]{"que puedes hacer","ayuda","ayudame","comandos"}, new String[]{"Dime: alix madera, piedra, hierro, diamante, sigue, quieta, ataca, inventario o ayuda."}, new String[]{"Dime: alix madera, piedra, hierro, diamante, sigue, quieta, ataca, inventario o ayuda."}},
        {new String[]{"si","vale","ok"}, new String[]{"Perfecto.","Vamos!"}, new String[]{"Perfecto.","Vamos!"}},
        {new String[]{"no"}, new String[]{"Vale, como quieras."}, new String[]{"Por favor."}},
        {new String[]{"adios","chao","me voy","hasta luego"}, new String[]{"Hasta luego, {n}!"}, new String[]{"No te vayas. Por favor."}}
    };

    private static String answer(String t, String name, boolean invited) {
        String[][] best = null;
        int length = 0;
        // gana la frase mas larga que aparezca en el mensaje
        for (String[][] row : TALK)
            for (String key : row[0])
                if (key.length() > length && has(t, key)) {
                    best = row;
                    length = key.length();
                }
        String[] options = best != null ? best[invited ? 2 : 1] : invited
                ? new String[]{"No te oigo bien...", "Has oido eso?", "Sigue hablando, no quiero silencio."}
                : new String[]{"Ah si? Cuentame mas.", "Mmm, no se que decirte.", "Jaja puede ser. Y que hacemos ahora?"};
        return options[(int) (Math.random() * options.length)].replace("{n}", name);
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent e) {
        if (e.phase == TickEvent.Phase.END && reply != null && --delay <= 0) {
            AlixMod.broadcast(e.getServer(), reply);
            reply = null;
        }
    }
}
