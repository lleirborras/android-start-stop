package com.furgo.nostartstop;

/**
 * The Help screen's text, in the columns of {@link Strings}. It names the controls by their translated labels;
 * quoted log lines stay English, as the log does.
 */
final class HelpText {
    private HelpText() {
    }

    static final String[][] ROWS = {
            {"HELP", "AJUDA", "AYUDA", "AIDE", "HILFE", "AIUTO", "AJUDA"},
            {"No Start-Stop {0}, by Lleïr Borràs", "No Start-Stop {0}, per Lleïr Borràs",
                    "No Start-Stop {0}, por Lleïr Borràs", "No Start-Stop {0}, par Lleïr Borràs",
                    "No Start-Stop {0}, von Lleïr Borràs", "No Start-Stop {0}, di Lleïr Borràs",
                    "No Start-Stop {0}, por Lleïr Borràs"},

            // The symbol
            {"Stop-start symbol", "Símbol de l'Stop & Start", "Símbolo del Stop & Start", "Symbole Stop & Start",
                    "Stop & Start-Symbol", "Simbolo dello Stop & Start", "Símbolo do Stop & Start"},
            {"The car does not report whether stop-start is on. The app works it out: the car turns stop-start on at "
                    + "every engine start, and each switch sent flips it. That is why the screen tags it ASSUMED. The "
                    + "instrument cluster is always right.",
                    "El cotxe no diu si l'Stop & Start està activat. L'aplicació ho dedueix: el cotxe l'activa a cada "
                    + "arrencada del motor, i cada ordre enviada l'inverteix. Per això la pantalla el marca com a "
                    + "SUPOSAT. El quadre d'instruments sempre té raó.",
                    "El coche no indica si el Stop & Start está activado. La aplicación lo deduce: el coche lo activa "
                    + "en cada arranque del motor, y cada orden enviada lo invierte. Por eso la pantalla lo marca como "
                    + "SUPUESTO. El cuadro de instrumentos siempre tiene razón.",
                    "Le véhicule n'indique pas si le Stop & Start est actif. L'application le déduit : le véhicule "
                    + "l'active à chaque démarrage du moteur, et chaque commande envoyée l'inverse. C'est pourquoi "
                    + "l'écran le marque SUPPOSÉ. Le tableau de bord a toujours raison.",
                    "Das Auto meldet nicht, ob Stop & Start an ist. Die App leitet es ab: Das Auto schaltet Stop & "
                    + "Start bei jedem Motorstart ein, und jeder gesendete Befehl kehrt es um. Deshalb kennzeichnet "
                    + "der Bildschirm es als ANGENOMMEN. Das Kombiinstrument hat immer recht.",
                    "L'auto non indica se lo Stop & Start è attivo. L'app lo deduce: l'auto lo attiva a ogni avvio "
                    + "del motore, e ogni comando inviato lo inverte. Per questo lo schermo lo indica come PRESUNTO. "
                    + "Il quadro strumenti ha sempre ragione.",
                    "O carro não indica se o Stop & Start está ligado. A app deduz: o carro liga-o em cada arranque do "
                    + "motor, e cada comando enviado inverte-o. Por isso o ecrã marca-o como PRESUMIDO. O painel de "
                    + "instrumentos tem sempre razão."},
            {"OFF / ON / UNKNOWN", "INACTIU / ACTIU / DESCONEGUT", "INACTIVO / ACTIVO / DESCONOCIDO",
                    "INACTIF / ACTIF / INCONNU", "AUS / AN / UNBEKANNT", "DISATTIVO / ATTIVO / SCONOSCIUTO",
                    "DESLIGADO / LIGADO / DESCONHECIDO"},
            {"The stop-start symbol, the \"A\" in a circular arrow, on a soft glow: green for ON and amber, struck "
                    + "through, for OFF, as the instrument cluster shows it; a dashed grey ring with \"?\" for UNKNOWN. "
                    + "The word beside it takes the same colour. The symbol is dimmed while the app cannot reach the car.",
                    "El símbol de l'Stop & Start, la «A» dins d'una fletxa circular, sobre una llum suau: verd per a "
                    + "ACTIU i ambre, ratllat, per a INACTIU, com el mostra el quadre d'instruments; un cercle gris "
                    + "discontinu amb «?» per a DESCONEGUT. La paraula del costat pren el mateix color. El símbol "
                    + "s'enfosqueix mentre l'aplicació no pot arribar al cotxe.",
                    "El símbolo del Stop & Start, la «A» dentro de una flecha circular, sobre un brillo suave: verde "
                    + "para ACTIVO y ámbar, tachado, para INACTIVO, como lo muestra el cuadro de instrumentos; un "
                    + "círculo gris discontinuo con «?» para DESCONOCIDO. La palabra de al lado toma el mismo color. "
                    + "El símbolo se atenúa mientras la aplicación no puede llegar al coche.",
                    "Le symbole Stop & Start, le « A » dans une flèche circulaire, sur un halo doux : vert pour ACTIF "
                    + "et ambre, barré, pour INACTIF, comme l'affiche le tableau de bord ; un cercle gris en pointillés "
                    + "avec « ? » pour INCONNU. Le mot à côté prend la même couleur. Le symbole est atténué tant que "
                    + "l'application ne peut pas joindre le véhicule.",
                    "Das Stop & Start-Symbol, das „A“ in einem Kreispfeil, auf sanftem Schein: grün für AN und "
                    + "bernsteinfarben, durchgestrichen, für AUS, wie es das Kombiinstrument zeigt; ein gestrichelter "
                    + "grauer Ring mit „?“ für UNBEKANNT. Das Wort daneben hat dieselbe Farbe. Das Symbol ist "
                    + "abgedunkelt, solange die App das Auto nicht erreicht.",
                    "Il simbolo dello Stop & Start, la «A» in una freccia circolare, su un alone tenue: verde per "
                    + "ATTIVO e ambra, barrato, per DISATTIVO, come lo mostra il quadro strumenti; un cerchio grigio "
                    + "tratteggiato con «?» per SCONOSCIUTO. La parola accanto prende lo stesso colore. Il simbolo è "
                    + "attenuato finché l'app non riesce a raggiungere l'auto.",
                    "O símbolo do Stop & Start, o «A» numa seta circular, sobre um brilho suave: verde para LIGADO e "
                    + "âmbar, riscado, para DESLIGADO, como o painel de instrumentos o mostra; um círculo cinzento "
                    + "tracejado com «?» para DESCONHECIDO. A palavra ao lado fica da mesma cor. O símbolo fica "
                    + "esbatido enquanto a app não consegue chegar ao carro."},
            {"The tag and the time", "L'etiqueta i l'hora", "La etiqueta y la hora", "L'étiquette et l'heure",
                    "Kennzeichen und Uhrzeit", "L'etichetta e l'ora", "A etiqueta e a hora"},
            {"Under the word. ASSUMED: what the app works out. FROM THE CAR: read back from the car (beta profiles). "
                    + "SENT: a switch went out while the app did not follow the ignition, so the screen shows what "
                    + "that switch implies until the next ignition off. Beside the tag: the time of the last switch in "
                    + "this ignition cycle, and whether it was automatic or a tap.",
                    "Sota la paraula. SUPOSAT: el que dedueix l'aplicació. DEL COTXE: llegit del cotxe (perfils beta). "
                    + "ENVIAT: ha sortit una ordre mentre l'aplicació no seguia el contacte, i la pantalla mostra el "
                    + "que implica fins que es torni a treure el contacte. Al costat de l'etiqueta: l'hora de l'últim "
                    + "canvi d'aquest cicle de contacte, i si va ser automàtic o tocat.",
                    "Debajo de la palabra. SUPUESTO: lo que deduce la aplicación. DEL COCHE: leído del coche (perfiles "
                    + "beta). ENVIADO: salió una orden mientras la aplicación no seguía el contacto, y la pantalla "
                    + "muestra lo que implica hasta que se vuelva a quitar el contacto. Junto a la etiqueta: la hora "
                    + "del último cambio de este ciclo de contacto, y si fue automático o con un toque.",
                    "Sous le mot. SUPPOSÉ : ce que l'application déduit. DU VÉHICULE : relu depuis le véhicule "
                    + "(profils bêta). ENVOYÉ : une commande est partie alors que l'application ne suivait pas le "
                    + "contact ; l'écran montre ce qu'elle implique jusqu'à la prochaine coupure du contact. À côté de "
                    + "l'étiquette : l'heure de la dernière commande de ce cycle de contact, et si elle était "
                    + "automatique ou manuelle.",
                    "Unter dem Wort. ANGENOMMEN: was die App ableitet. VOM AUTO: vom Auto zurückgelesen "
                    + "(Beta-Profile). GESENDET: Ein Befehl ging hinaus, während die App der Zündung nicht folgte; der "
                    + "Bildschirm zeigt, was er bewirkt, bis zur nächsten Zündung aus. Neben dem Kennzeichen: die "
                    + "Uhrzeit des letzten Schaltbefehls in diesem Zündzyklus und ob er automatisch oder per Tippen "
                    + "kam.",
                    "Sotto la parola. PRESUNTO: ciò che l'app deduce. DALL'AUTO: riletto dall'auto (profili beta). "
                    + "INVIATO: è partito un comando mentre l'app non seguiva l'accensione, quindi lo schermo mostra "
                    + "ciò che implica fino al prossimo spegnimento. Accanto all'etichetta: l'ora dell'ultimo comando "
                    + "in questo ciclo di accensione, e se era automatico o a mano.",
                    "Por baixo da palavra. PRESUMIDO: o que a app deduz. DO CARRO: lido do carro (perfis beta). "
                    + "ENVIADO: saiu um comando enquanto a app não seguia a ignição, por isso o ecrã mostra o que esse "
                    + "comando implica até a ignição voltar a ser desligada. Ao lado da etiqueta: a hora do último "
                    + "comando neste ciclo de ignição, e se foi automático ou por toque."},
            {"The app did not follow the ignition: Switch off at engine start is off, the ignition was switched off, "
                    + "the head unit restarted, or the app gets no power messages from the head unit.",
                    "L'aplicació no ha seguit el contacte: Desactiva en arrencar el motor està desactivat, s'ha tret "
                    + "el contacte, la ràdio s'ha reiniciat o l'aplicació no rep missatges d'alimentació de la ràdio.",
                    "La aplicación no ha seguido el contacto: Desactivar al arrancar el motor está desactivado, se "
                    + "quitó el contacto, la radio se reinició o la aplicación no recibe mensajes de alimentación de "
                    + "la radio.",
                    "L'application n'a pas suivi le contact : Désactiver au démarrage du moteur est désactivé, le "
                    + "contact a été coupé, l'autoradio a redémarré, ou l'application ne reçoit aucun message "
                    + "d'alimentation de l'autoradio.",
                    "Die App ist der Zündung nicht gefolgt: Beim Motorstart ausschalten ist aus, die Zündung wurde "
                    + "ausgeschaltet, das Radio wurde neu gestartet, oder die App bekommt vom Radio keine "
                    + "Stromzustandsmeldungen.",
                    "L'app non ha seguito l'accensione: Disattiva all'avvio del motore è disattivato, il quadro è "
                    + "stato spento, l'autoradio si è riavviata, o l'app non riceve messaggi di alimentazione "
                    + "dall'autoradio.",
                    "A app não seguiu a ignição: Desligar ao arrancar o motor está desligado, a ignição foi desligada, "
                    + "o rádio reiniciou, ou a app não recebe mensagens de alimentação do rádio."},
            {"Sends one switch to the car, the same command as the car's own menu. Check the instrument cluster after "
                    + "it. Under its label: what a tap does, Turns it OFF or Turns it ON. While it waits for the car it "
                    + "says Sending… with an amber bar along its bottom.",
                    "Envia una ordre al cotxe, la mateixa que el menú del cotxe. Després comprova el quadre "
                    + "d'instruments. Sota l'etiqueta: què fa un toc, El desactiva o L'activa. Mentre espera el cotxe "
                    + "diu Enviant… amb una barra ambre a la part inferior.",
                    "Envía una orden al coche, la misma que el menú del coche. Después comprueba el cuadro de "
                    + "instrumentos. Debajo de la etiqueta: qué hace un toque, Lo desactiva o Lo activa. Mientras "
                    + "espera al coche dice Enviando… con una barra ámbar en la parte inferior.",
                    "Envoie une commande au véhicule, la même que le menu du véhicule. Vérifiez ensuite le tableau de "
                    + "bord. Sous le libellé : ce que fait un toucher, Le désactive ou L'active. Pendant qu'il attend "
                    + "le véhicule, il indique Envoi… avec une barre ambre en bas.",
                    "Sendet einen Schaltbefehl an das Auto, denselben wie das Menü des Autos. Prüfen Sie danach das "
                    + "Kombiinstrument. Unter der Beschriftung: was ein Tippen bewirkt, Schaltet es AUS oder Schaltet "
                    + "es AN. Solange er auf das Auto wartet, zeigt er Wird gesendet… mit einem bernsteinfarbenen "
                    + "Balken unten.",
                    "Invia un comando all'auto, lo stesso del menu dell'auto. Poi controlla il quadro strumenti. Sotto "
                    + "l'etichetta: cosa fa un tocco, Lo disattiva o Lo attiva. Mentre attende l'auto dice Invio… con "
                    + "una barra ambra in basso.",
                    "Envia um comando ao carro, o mesmo do menu do carro. Depois verifique o painel de instrumentos. "
                    + "Por baixo da etiqueta: o que faz um toque, Desliga-o ou Liga-o. Enquanto espera pelo carro diz "
                    + "A enviar… com uma barra âmbar em baixo."},
            {"Hold the symbol", "Mantén premut el símbol", "Mantén pulsado el símbolo", "Maintenir le symbole",
                    "Symbol halten", "Tieni premuto il simbolo", "Manter o símbolo premido"},
            {"Touch and hold the symbol for under a second to switch, the same as the button: a thin circle fills "
                    + "around it while you hold. Let go early and nothing is sent. A short tap does nothing.",
                    "Mantén premut el símbol menys d'un segon per commutar, igual que el botó: mentre el prems, un "
                    + "cercle fi s'omple al seu voltant. Si el deixes abans, no s'envia res. Un toc curt no fa res.",
                    "Mantén pulsado el símbolo menos de un segundo para cambiar, igual que el botón: mientras lo "
                    + "pulsas, un círculo fino se llena a su alrededor. Si lo sueltas antes, no se envía nada. Un "
                    + "toque corto no hace nada.",
                    "Maintenez le symbole moins d'une seconde pour basculer, comme le bouton : un fin cercle se "
                    + "remplit autour pendant que vous maintenez. Relâchez trop tôt et rien n'est envoyé. Un toucher "
                    + "bref ne fait rien.",
                    "Halten Sie das Symbol knapp eine Sekunde, um umzuschalten, wie mit der Taste: Ein dünner Kreis "
                    + "füllt sich darum, solange Sie halten. Lassen Sie früher los, wird nichts gesendet. Kurzes "
                    + "Tippen bewirkt nichts.",
                    "Tieni premuto il simbolo per meno di un secondo per commutare, come il pulsante: un cerchio "
                    + "sottile si riempie intorno mentre tieni premuto. Se lasci prima, non viene inviato nulla. Un "
                    + "tocco breve non fa nulla.",
                    "Mantenha o símbolo premido menos de um segundo para alternar, tal como o botão: um círculo fino "
                    + "enche-se à volta enquanto o mantém. Se largar antes, nada é enviado. Um toque curto não faz "
                    + "nada."},
            {"The line above the button", "La línia sobre el botó", "La línea sobre el botón",
                    "La ligne au-dessus du bouton", "Die Zeile über der Taste", "La riga sopra il pulsante",
                    "A linha acima do botão"},
            {"One line: what just happened, such as Sent at 14:50, or what to do next.",
                    "Una línia: el que acaba de passar, com ara Enviat a les 14:50, o què cal fer ara.",
                    "Una línea: lo que acaba de pasar, como Enviado a las 14:50, o qué hacer a continuación.",
                    "Une ligne : ce qui vient de se passer, comme Envoyé à 14:50, ou ce qu'il faut faire ensuite.",
                    "Eine Zeile: was gerade geschah, etwa Gesendet um 14:50, oder was als Nächstes zu tun ist.",
                    "Una riga: ciò che è appena successo, come Inviato alle 14:50, o cosa fare dopo.",
                    "Uma linha: o que acabou de acontecer, como Enviado às 14:50, ou o que fazer a seguir."},
            {"Started / Stopped", "Actiu / Inactiu", "Activo / Inactivo", "Actif / Inactif", "An / Aus",
                    "Attivo / Disattivo", "Ligado / Desligado"},
            {"Shown while the state is unknown. Tap what the instrument cluster shows: Started if stop-start is on, "
                    + "Stopped if it is off. Sends nothing to the car. Greyed out while the app cannot follow the "
                    + "ignition.",
                    "Es mostren mentre l'estat és desconegut. Toca el que mostra el quadre d'instruments: Actiu si "
                    + "l'Stop & Start està activat, Inactiu si està desactivat. No envia res al cotxe. Apareixen en "
                    + "gris mentre l'aplicació no pot seguir el contacte.",
                    "Se muestran mientras el estado es desconocido. Toca lo que muestra el cuadro de instrumentos: "
                    + "Activo si el Stop & Start está activado, Inactivo si está desactivado. No envía nada al coche. "
                    + "Aparecen en gris mientras la aplicación no puede seguir el contacto.",
                    "Affichés tant que l'état est inconnu. Touchez ce qu'indique le tableau de bord : Actif si le "
                    + "Stop & Start est actif, Inactif s'il est désactivé. N'envoie rien au véhicule. Grisés tant que "
                    + "l'application ne peut pas suivre le contact.",
                    "Werden angezeigt, solange der Zustand unbekannt ist. Tippen Sie, was das Kombiinstrument zeigt: "
                    + "An, wenn Stop & Start an ist, Aus, wenn es aus ist. Sendet nichts an das Auto. Ausgegraut, "
                    + "solange die App der Zündung nicht folgen kann.",
                    "Mostrati finché lo stato è sconosciuto. Tocca ciò che mostra il quadro strumenti: Attivo se lo "
                    + "Stop & Start è attivo, Disattivo se è disattivato. Non invia nulla all'auto. In grigio finché "
                    + "l'app non può seguire l'accensione.",
                    "Aparecem enquanto o estado é desconhecido. Toque no que o painel de instrumentos mostra: Ligado "
                    + "se o Stop & Start estiver ligado, Desligado se estiver desligado. Não envia nada ao carro. A "
                    + "cinzento enquanto a app não consegue seguir a ignição."},
            {"Tap it when the instrument cluster disagrees with the screen. It flips the shown state and writes a line "
                    + "to the log, up to a daily limit. Sends nothing to the car.",
                    "Toca-ho quan el quadre d'instruments no coincideix amb la pantalla. Inverteix l'estat mostrat i "
                    + "escriu una línia al registre, fins a un límit diari. No envia res al cotxe.",
                    "Tócalo cuando el cuadro de instrumentos no coincide con la pantalla. Invierte el estado mostrado "
                    + "y escribe una línea en el registro, hasta un límite diario. No envía nada al coche.",
                    "Touchez-le quand le tableau de bord ne correspond pas à l'écran. Il inverse l'état affiché et "
                    + "écrit une ligne dans le journal, dans une limite par jour. N'envoie rien au véhicule.",
                    "Tippen Sie darauf, wenn das Kombiinstrument nicht zum Bildschirm passt. Es kehrt den angezeigten "
                    + "Zustand um und schreibt eine Zeile ins Protokoll, bis zu einem Tageslimit. Sendet nichts an "
                    + "das Auto.",
                    "Toccalo quando il quadro strumenti non corrisponde allo schermo. Inverte lo stato mostrato e "
                    + "scrive una riga nel registro, fino a un limite giornaliero. Non invia nulla all'auto.",
                    "Toque quando o painel de instrumentos não coincide com o ecrã. Inverte o estado mostrado e "
                    + "escreve uma linha no registo, até um limite diário. Não envia nada ao carro."},

            // The panel
            {"When something is wrong", "Quan alguna cosa no va bé", "Cuando algo va mal", "Quand quelque chose ne va pas",
                    "Wenn etwas nicht stimmt", "Quando qualcosa non va", "Quando algo está mal"},
            {"A panel above the button says what keeps stop-start from being switched off, with one button that fixes "
                    + "it. One problem shows at a time, the most pressing first. Help in the panel opens the part of "
                    + "this screen about it.",
                    "Un plafó sobre el botó diu què impedeix desactivar l'Stop & Start, amb un botó que ho resol. Es "
                    + "mostra un problema cada cop, primer el més urgent. Ajuda al plafó obre la part d'aquesta "
                    + "pantalla que en parla.",
                    "Un panel sobre el botón dice qué impide desactivar el Stop & Start, con un botón que lo resuelve. "
                    + "Se muestra un problema cada vez, primero el más urgente. Ayuda en el panel abre la parte de "
                    + "esta pantalla que trata de ello.",
                    "Un panneau au-dessus du bouton indique ce qui empêche de désactiver le Stop & Start, avec un "
                    + "bouton qui y remédie. Un seul problème s'affiche à la fois, le plus urgent d'abord. Aide dans "
                    + "le panneau ouvre la partie de cet écran qui en parle.",
                    "Ein Feld über der Taste nennt, was das Ausschalten von Stop & Start verhindert, mit einer Taste, "
                    + "die es behebt. Es erscheint ein Problem nach dem anderen, das dringendste zuerst. Hilfe im Feld "
                    + "öffnet den passenden Teil dieses Bildschirms.",
                    "Un pannello sopra il pulsante dice cosa impedisce di disattivare lo Stop & Start, con un pulsante "
                    + "che lo risolve. Compare un problema alla volta, prima il più urgente. Aiuto nel pannello apre "
                    + "la parte di questa schermata che ne parla.",
                    "Um painel acima do botão diz o que impede de desligar o Stop & Start, com um botão que o resolve. "
                    + "Aparece um problema de cada vez, o mais urgente primeiro. Ajuda no painel abre a parte deste "
                    + "ecrã sobre o assunto."},
            {"Set up your car opens the car setup.", "Configura el cotxe obre la configuració del cotxe.",
                    "Configurar el coche abre la configuración del coche.",
                    "Configurer le véhicule ouvre la configuration du véhicule.",
                    "Auto einrichten öffnet die Fahrzeugeinrichtung.",
                    "Configura l'auto apre la configurazione dell'auto.",
                    "Configurar o carro abre a configuração do carro."},
            {"Change CAN box opens the car setup.", "Canvia la caixa CAN obre la configuració del cotxe.",
                    "Cambiar caja CAN abre la configuración del coche.",
                    "Changer de boîtier CAN ouvre la configuration du véhicule.",
                    "CAN-Box ändern öffnet die Fahrzeugeinrichtung.",
                    "Cambia box CAN apre la configurazione dell'auto.",
                    "Mudar caixa CAN abre a configuração do carro."},
            {"Red. Try Beta: reach the car without adb opens that switch in Settings. When it is already on, or the "
                    + "link failed some other way, the button opens this help instead.",
                    "Vermell. Prova Beta: connecta amb el cotxe sense adb obre aquest interruptor a Configuració. Si "
                    + "ja està activat, o l'enllaç ha fallat d'una altra manera, el botó obre aquesta ajuda.",
                    "Rojo. Probar Beta: conectar con el coche sin adb abre ese interruptor en Ajustes. Si ya está "
                    + "activado, o el enlace falló de otra forma, el botón abre esta ayuda.",
                    "Rouge. Essayer Bêta : joindre le véhicule sans adb ouvre ce réglage dans Réglages. S'il est déjà "
                    + "actif, ou si la liaison a échoué autrement, le bouton ouvre cette aide.",
                    "Rot. Beta testen: Auto ohne adb erreichen öffnet diesen Schalter in den Einstellungen. Ist er "
                    + "schon an oder ist die Verbindung anders fehlgeschlagen, öffnet die Taste diese Hilfe.",
                    "Rosso. Prova Beta: raggiungi l'auto senza adb apre quell'interruttore nelle Impostazioni. Se è "
                    + "già attivo, o il collegamento non è riuscito per altri motivi, il pulsante apre questo aiuto.",
                    "Vermelho. Experimentar Beta: ligar ao carro sem adb abre esse interruptor nas Definições. Se já "
                    + "estiver ligado, ou a ligação falhou de outra forma, o botão abre esta ajuda."},
            {"Red. A tap's switch never went out. Try again sends it again.",
                    "Vermell. L'ordre d'un toc no ha sortit. Torna-ho a provar la torna a enviar.",
                    "Rojo. La orden de un toque no llegó a salir. Reintentar la vuelve a enviar.",
                    "Rouge. La commande d'un toucher n'est jamais partie. Réessayer la renvoie.",
                    "Rot. Der Befehl eines Tippens ging nie hinaus. Erneut versuchen sendet ihn noch einmal.",
                    "Rosso. Il comando di un tocco non è mai partito. Riprova lo invia di nuovo.",
                    "Vermelho. O comando de um toque nunca saiu. Tentar de novo volta a enviá-lo."},
            {"Switch now sends one switch, the same as the button.",
                    "Commuta ara envia una ordre, igual que el botó.", "Cambiar ahora envía una orden, igual que el botón.",
                    "Basculer maintenant envoie une commande, comme le bouton.",
                    "Jetzt umschalten sendet einen Schaltbefehl, wie die Taste.",
                    "Commuta ora invia un comando, come il pulsante.", "Alternar agora envia um comando, tal como o botão."},
            {"Turn on switches on Switch off at engine start.", "Activa activa Desactiva en arrencar el motor.",
                    "Activar activa Desactivar al arrancar el motor.",
                    "Activer active Désactiver au démarrage du moteur.",
                    "Einschalten schaltet Beim Motorstart ausschalten ein.",
                    "Attiva attiva Disattiva all'avvio del motore.", "Ligar liga Desligar ao arrancar o motor."},
            {"Background start opens that switch in Settings.", "Inici en segon pla obre aquest interruptor a Configuració.",
                    "Inicio en segundo plano abre ese interruptor en Ajustes.",
                    "Démarrage en arrière-plan ouvre ce réglage dans Réglages.",
                    "Start im Hintergrund öffnet diesen Schalter in den Einstellungen.",
                    "Avvio in background apre quell'interruttore nelle Impostazioni.",
                    "Arranque em segundo plano abre esse interruptor nas Definições."},

            // The car
            {"The app sends nothing to the car until you confirm which car it is. It asks once after it is installed "
                    + "or updated, again when the head unit's CAN box setting changes, and when a stable release "
                    + "replaces a beta whose untested CAN box it does not offer.",
                    "L'aplicació no envia res al cotxe fins que confirmis quin cotxe és. Ho pregunta un cop després "
                    + "d'instal·lar-la o actualitzar-la, de nou quan canvia la configuració de la caixa CAN de la "
                    + "ràdio, i quan una versió estable substitueix una beta amb una caixa CAN sense provar que no "
                    + "ofereix.",
                    "La aplicación no envía nada al coche hasta que confirmes qué coche es. Lo pregunta una vez tras "
                    + "instalarla o actualizarla, de nuevo cuando cambia el ajuste de caja CAN de la radio, y cuando "
                    + "una versión estable sustituye a una beta con una caja CAN sin probar que no ofrece.",
                    "L'application n'envoie rien au véhicule tant que vous n'avez pas confirmé de quel véhicule il "
                    + "s'agit. Elle le demande une fois après l'installation ou la mise à jour, de nouveau quand le "
                    + "réglage de boîtier CAN de l'autoradio change, et quand une version stable remplace une bêta "
                    + "dont elle ne propose pas le boîtier CAN non testé.",
                    "Die App sendet nichts an das Auto, bis Sie bestätigen, welches Auto es ist. Sie fragt einmal "
                    + "nach der Installation oder einem Update, erneut wenn sich die CAN-Box-Einstellung des Radios "
                    + "ändert, und wenn eine stabile Version eine Beta ersetzt, deren ungetestete CAN-Box sie nicht "
                    + "anbietet.",
                    "L'app non invia nulla all'auto finché non confermi di quale auto si tratta. Lo chiede una volta "
                    + "dopo l'installazione o l'aggiornamento, di nuovo quando cambia l'impostazione del box CAN "
                    + "dell'autoradio, e quando una versione stabile sostituisce una beta il cui box CAN non testato "
                    + "non è offerto.",
                    "A app não envia nada ao carro até confirmar qual é o carro. Pergunta uma vez depois de instalada "
                    + "ou atualizada, de novo quando muda a definição de caixa CAN do rádio, e quando uma versão "
                    + "estável substitui uma beta cuja caixa CAN não testada ela não oferece."},
            {"First start", "Primer inici", "Primer inicio", "Premier démarrage", "Erster Start", "Primo avvio",
                    "Primeiro arranque"},
            {"A new install opens a short guide: what the app does, your car's CAN box, Switch off at engine start "
                    + "(on by default) with Background start, and, in builds that can share diagnostics, the "
                    + "diagnostics question. Back goes one step back; Skip only passes the welcome and the automatic "
                    + "step. Left before Done, it opens again the next time you open the app.",
                    "Una instal·lació nova obre una guia breu: què fa l'aplicació, la caixa CAN del cotxe, Desactiva "
                    + "en arrencar el motor (activat per defecte) amb Inici en segon pla i, a les versions que poden "
                    + "compartir diagnòstics, la pregunta dels diagnòstics. Enrere torna un pas; Omet només salta la "
                    + "benvinguda i el pas automàtic. Si la deixes abans de Fet, es torna a obrir el pròxim cop que "
                    + "obris l'aplicació.",
                    "Una instalación nueva abre una guía breve: qué hace la aplicación, la caja CAN del coche, "
                    + "Desactivar al arrancar el motor (activado por defecto) con Inicio en segundo plano y, en las "
                    + "versiones que pueden compartir diagnósticos, la pregunta de los diagnósticos. Atrás vuelve un "
                    + "paso; Omitir solo salta la bienvenida y el paso automático. Si la dejas antes de Hecho, se "
                    + "vuelve a abrir la próxima vez que abras la aplicación.",
                    "Une nouvelle installation ouvre un court guide : ce que fait l'application, le boîtier CAN du "
                    + "véhicule, Désactiver au démarrage du moteur (activé par défaut) avec Démarrage en arrière-plan "
                    + "et, dans les versions qui peuvent partager les diagnostics, la question des diagnostics. Retour "
                    + "revient d'une étape ; Passer ne saute que l'accueil et l'étape automatique. Quitté avant "
                    + "Terminé, il s'ouvre de nouveau la prochaine fois que vous ouvrez l'application.",
                    "Eine neue Installation öffnet eine kurze Anleitung: was die App tut, die CAN-Box Ihres Autos, "
                    + "Beim Motorstart ausschalten (standardmäßig an) mit Start im Hintergrund und, in Versionen, die "
                    + "Diagnosen teilen können, die Diagnosefrage. Zurück geht einen Schritt zurück; Überspringen "
                    + "überspringt nur die Begrüßung und den Automatik-Schritt. Vor Fertig verlassen, öffnet sie sich "
                    + "beim nächsten Öffnen der App erneut.",
                    "Una nuova installazione apre una breve guida: cosa fa l'app, il box CAN dell'auto, Disattiva "
                    + "all'avvio del motore (attivo di default) con Avvio in background e, nelle versioni che possono "
                    + "condividere la diagnostica, la domanda sulla diagnostica. Indietro torna di un passo; Salta "
                    + "salta solo il benvenuto e il passo automatico. Se la lasci prima di Fatto, si riapre la "
                    + "prossima volta che apri l'app.",
                    "Uma instalação nova abre um guia curto: o que a app faz, a caixa CAN do carro, Desligar ao "
                    + "arrancar o motor (ligado por omissão) com Arranque em segundo plano e, nas versões que podem "
                    + "partilhar diagnósticos, a pergunta dos diagnósticos. Voltar recua um passo; Saltar só passa a "
                    + "boas-vindas e o passo automático. Se sair antes de Concluído, volta a abrir da próxima vez que "
                    + "abrir a app."},
            {"Shown in amber at the top until you confirm; tap it to open the car setup. The switch button is grey "
                    + "and nothing is sent, also not at engine start.",
                    "Es mostra en ambre a dalt fins que confirmis; toca-ho per obrir la configuració del cotxe. El "
                    + "botó de commutar és gris i no s'envia res, tampoc en arrencar el motor.",
                    "Se muestra en ámbar arriba hasta que confirmes; tócalo para abrir la configuración del coche. "
                    + "El botón de cambiar está gris y no se envía nada, tampoco al arrancar el motor.",
                    "Affiché en ambre en haut jusqu'à votre confirmation ; touchez-le pour ouvrir la configuration du "
                    + "véhicule. Le bouton de bascule est gris et rien n'est envoyé, pas même au démarrage du moteur.",
                    "Erscheint oben in Bernstein, bis Sie bestätigen; tippen Sie darauf, um die Fahrzeugeinrichtung "
                    + "zu öffnen. Die Umschalttaste ist grau und es wird nichts gesendet, auch nicht beim Motorstart.",
                    "Mostrato in ambra in alto finché non confermi; toccalo per aprire la configurazione dell'auto. "
                    + "Il pulsante di commutazione è grigio e non viene inviato nulla, nemmeno all'avvio del motore.",
                    "Aparece a âmbar no topo até confirmar; toque para abrir a configuração do carro. O botão de "
                    + "alternar fica cinzento e nada é enviado, nem ao arrancar o motor."},
            {"Confirm: send nothing. The app sends nothing and shows CAR NOT SUPPORTED.",
                    "Confirma: no enviïs res. L'aplicació no envia res i mostra COTXE NO COMPATIBLE.",
                    "Confirmar: no enviar nada. La aplicación no envía nada y muestra COCHE NO COMPATIBLE.",
                    "Confirmer : ne rien envoyer. L'application n'envoie rien et affiche VÉHICULE NON PRIS EN CHARGE.",
                    "Bestätigen: nichts senden. Die App sendet nichts und zeigt AUTO NICHT UNTERSTÜTZT.",
                    "Conferma: non inviare nulla. L'app non invia nulla e mostra AUTO NON SUPPORTATA.",
                    "Confirmar: não enviar nada. A app não envia nada e mostra CARRO NÃO SUPORTADO."},
            {"Closes the setup and sends nothing. The top keeps saying SET UP YOUR CAR. Opened from Settings it reads "
                    + "Cancel and keeps the CAN box you had.",
                    "Tanca la configuració i no envia res. A dalt continua dient CONFIGURA EL COTXE. Obert des de "
                    + "Configuració diu Cancel·la i manté la caixa CAN que tenies.",
                    "Cierra la configuración y no envía nada. Arriba sigue diciendo CONFIGURA EL COCHE. Abierto desde "
                    + "Ajustes dice Cancelar y mantiene la caja CAN que tenías.",
                    "Ferme la configuration et n'envoie rien. Le haut affiche toujours CONFIGURER LE VÉHICULE. Ouvert "
                    + "depuis Réglages, il indique Annuler et garde le boîtier CAN que vous aviez.",
                    "Schließt die Einrichtung und sendet nichts. Oben steht weiter AUTO EINRICHTEN. Aus den "
                    + "Einstellungen geöffnet, heißt es Abbrechen und behält Ihre bisherige CAN-Box.",
                    "Chiude la configurazione e non invia nulla. In alto resta CONFIGURA L'AUTO. Aperto dalle "
                    + "Impostazioni dice Annulla e mantiene il box CAN che avevi.",
                    "Fecha a configuração e não envia nada. No topo continua CONFIGURAR O CARRO. Aberto a partir das "
                    + "Definições diz Cancelar e mantém a caixa CAN que tinha."},
            {"The CAN box cards", "Les targetes de caixa CAN", "Las tarjetas de caja CAN", "Les cartes de boîtier CAN",
                    "Die CAN-Box-Karten", "Le schede dei box CAN", "Os cartões de caixa CAN"},
            {"One card per CAN box, with your last pick or the box the head unit reports selected. The box the head "
                    + "unit reports, if this build offers it, comes first; it is tagged MATCHES THIS HEAD UNIT when "
                    + "the head unit names it. Stable releases list only PSA with a Raise box, the one tested on a car "
                    + "(TESTED). Beta builds also list untested boxes under BETA · UNTESTED: VW, Honda, Haval and "
                    + "other PSA boxes on Topway units, and PSA with a Raise box on FYT or Microntek units. Tap a card, "
                    + "then Confirm.",
                    "Una targeta per caixa CAN, amb la teva última tria o la caixa que indica la ràdio seleccionada. "
                    + "La caixa que indica la ràdio, si aquesta versió l'ofereix, va primer; porta l'etiqueta "
                    + "COINCIDEIX AMB LA RÀDIO quan la ràdio la nomena. Les versions estables només mostren PSA amb "
                    + "caixa Raise, la provada en un cotxe (PROVADA). Les versions beta també mostren caixes sense "
                    + "provar a BETA · SENSE PROVAR: VW, Honda, Haval i altres caixes PSA en ràdios Topway, i PSA amb "
                    + "caixa Raise en ràdios FYT o Microntek. Toca una targeta i després Confirma.",
                    "Una tarjeta por caja CAN, con tu última elección o la caja que indica la radio seleccionada. La "
                    + "caja que indica la radio, si esta versión la ofrece, va primero; lleva la etiqueta COINCIDE CON "
                    + "LA RADIO cuando la radio la nombra. Las versiones estables solo muestran PSA con caja Raise, "
                    + "la probada en un coche (PROBADA). Las versiones beta también muestran cajas sin probar en BETA "
                    + "· SIN PROBAR: VW, Honda, Haval y otras cajas PSA en radios Topway, y PSA con caja Raise en "
                    + "radios FYT o Microntek. Toca una tarjeta y luego Confirmar.",
                    "Une carte par boîtier CAN, avec votre dernier choix ou le boîtier indiqué par l'autoradio "
                    + "sélectionné. Le boîtier indiqué par l'autoradio, si cette version le propose, vient en premier ; "
                    + "il porte l'étiquette CORRESPOND À L'AUTORADIO quand l'autoradio le nomme. Les versions stables "
                    + "ne proposent que PSA avec boîtier Raise, celui testé sur un véhicule (TESTÉ). Les versions bêta "
                    + "proposent aussi des boîtiers non testés sous BÊTA · NON TESTÉ : VW, Honda, Haval et d'autres "
                    + "boîtiers PSA sur autoradios Topway, et PSA avec boîtier Raise sur autoradios FYT ou Microntek. "
                    + "Touchez une carte, puis Confirmer.",
                    "Eine Karte pro CAN-Box, Ihre letzte Wahl oder die vom Radio gemeldete Box ist ausgewählt. Die "
                    + "vom Radio gemeldete Box steht, wenn diese Version sie anbietet, zuerst; sie trägt PASST ZU "
                    + "DIESEM RADIO, wenn das Radio sie nennt. Stabile Versionen listen nur PSA mit Raise-Box, die an "
                    + "einem Auto getestete (GETESTET). Beta-Versionen listen unter BETA · UNGETESTET auch ungetestete "
                    + "Boxen: VW, Honda, Haval und andere PSA-Boxen an Topway-Radios sowie PSA mit Raise-Box an FYT- "
                    + "oder Microntek-Radios. Tippen Sie auf eine Karte, dann auf Bestätigen.",
                    "Una scheda per box CAN, con la tua ultima scelta o il box indicato dall'autoradio selezionato. "
                    + "Il box indicato dall'autoradio, se questa versione lo offre, viene per primo; ha l'etichetta "
                    + "CORRISPONDE ALL'AUTORADIO quando l'autoradio lo nomina. Le versioni stabili elencano solo PSA "
                    + "con box Raise, quello testato su un'auto (TESTATO). Le versioni beta elencano anche box non "
                    + "testati sotto BETA · NON TESTATO: VW, Honda, Haval e altri box PSA su autoradio Topway, e PSA "
                    + "con box Raise su autoradio FYT o Microntek. Tocca una scheda, poi Conferma.",
                    "Um cartão por caixa CAN, com a sua última escolha ou a caixa que o rádio indica selecionada. A "
                    + "caixa que o rádio indica, se esta versão a oferecer, vem primeiro; tem a etiqueta CORRESPONDE AO "
                    + "RÁDIO quando o rádio a nomeia. As versões estáveis só mostram PSA com caixa Raise, a testada "
                    + "num carro (TESTADA). As versões beta mostram também caixas não testadas em BETA · NÃO TESTADA: "
                    + "VW, Honda, Haval e outras caixas PSA em rádios Topway, e PSA com caixa Raise em rádios FYT ou "
                    + "Microntek. Toque num cartão e depois em Confirmar."},
            {"Shown instead of Confirm for a box other than the one the head unit reports, with a warning beside it. "
                    + "Tap it only if you know the head unit is set up wrong.",
                    "Apareix en lloc de Confirma per a una caixa diferent de la que indica la ràdio, amb un avís al "
                    + "costat. Toca-ho només si saps que la ràdio està mal configurada.",
                    "Aparece en lugar de Confirmar para una caja distinta de la que indica la radio, con un aviso al "
                    + "lado. Tócalo solo si sabes que la radio está mal configurada.",
                    "Affiché à la place de Confirmer pour un boîtier autre que celui indiqué par l'autoradio, avec un "
                    + "avertissement à côté. Touchez-le seulement si vous savez que l'autoradio est mal configuré.",
                    "Erscheint statt Bestätigen für eine andere Box als die vom Radio gemeldete, mit einer Warnung "
                    + "daneben. Tippen Sie nur darauf, wenn Sie wissen, dass das Radio falsch eingerichtet ist.",
                    "Compare al posto di Conferma per un box diverso da quello indicato dall'autoradio, con un avviso "
                    + "accanto. Toccalo solo se sai che l'autoradio è configurata male.",
                    "Aparece em vez de Confirmar para uma caixa diferente da que o rádio indica, com um aviso ao "
                    + "lado. Toque só se souber que o rádio está mal configurado."},
            {"Settings", "Configuració", "Ajustes", "Réglages", "Einstellungen", "Impostazioni", "Definições"},
            {"Opens from the gear at the top of the main screen. Its groups, the most used first: AUTOMATIC (Switch "
                    + "off at engine start, Background start), YOUR CAR (the car the head unit reports, the confirmed "
                    + "CAN box and Change CAN box, which opens the same cards), DIAGNOSTICS (Share diagnostics, Show "
                    + "log, Record car data), UPDATES (the update checks and the Beta program), BETA and LANGUAGE "
                    + "(System default follows the head unit's language; or pick one of the app's seven).",
                    "S'obre amb l'engranatge de dalt de la pantalla principal. Els grups, primer els més usats: "
                    + "AUTOMÀTIC (Desactiva en arrencar el motor, Inici en segon pla), EL TEU COTXE (el cotxe que "
                    + "indica la ràdio, la caixa CAN confirmada i Canvia la caixa CAN, que obre les mateixes "
                    + "targetes), DIAGNÒSTICS (Comparteix diagnòstics, Mostra el registre, Registra dades del cotxe), "
                    + "ACTUALITZACIONS (la cerca d'actualitzacions i el Programa beta), BETA i IDIOMA (El del sistema "
                    + "segueix l'idioma de la ràdio; o tria'n un dels set de l'aplicació).",
                    "Se abre con el engranaje de arriba de la pantalla principal. Sus grupos, primero los más usados: "
                    + "AUTOMÁTICO (Desactivar al arrancar el motor, Inicio en segundo plano), TU COCHE (el coche que "
                    + "indica la radio, la caja CAN confirmada y Cambiar caja CAN, que abre las mismas tarjetas), "
                    + "DIAGNÓSTICOS (Compartir diagnósticos, Ver registro, Registrar datos del coche), "
                    + "ACTUALIZACIONES (la búsqueda de actualizaciones y el Programa beta), BETA e IDIOMA (El del "
                    + "sistema sigue el idioma de la radio; o elige uno de los siete de la aplicación).",
                    "S'ouvre avec l'engrenage en haut de l'écran principal. Ses groupes, les plus utilisés d'abord : "
                    + "AUTOMATIQUE (Désactiver au démarrage du moteur, Démarrage en arrière-plan), VOTRE VÉHICULE (le "
                    + "véhicule indiqué par l'autoradio, le boîtier CAN confirmé et Changer de boîtier CAN, qui ouvre "
                    + "les mêmes cartes), DIAGNOSTICS (Partager les diagnostics, Afficher le journal, Enregistrer les "
                    + "données du véhicule), MISES À JOUR (la recherche de mises à jour et le Programme bêta), BÊTA "
                    + "et LANGUE (Celle du système suit la langue de l'autoradio ; ou choisissez l'une des sept de "
                    + "l'application).",
                    "Öffnet sich über das Zahnrad oben auf dem Hauptbildschirm. Die Gruppen, die meistgenutzten "
                    + "zuerst: AUTOMATIK (Beim Motorstart ausschalten, Start im Hintergrund), IHR AUTO (das vom Radio "
                    + "gemeldete Auto, die bestätigte CAN-Box und CAN-Box ändern, das dieselben Karten öffnet), "
                    + "DIAGNOSE (Diagnose teilen, Protokoll anzeigen, Fahrzeugdaten aufzeichnen), UPDATES (die "
                    + "Update-Suche und das Beta-Programm), BETA und SPRACHE (Systemsprache folgt der Sprache des "
                    + "Radios; oder wählen Sie eine der sieben der App).",
                    "Si apre con l'ingranaggio in alto nella schermata principale. I suoi gruppi, i più usati prima: "
                    + "AUTOMATICO (Disattiva all'avvio del motore, Avvio in background), LA TUA AUTO (l'auto indicata "
                    + "dall'autoradio, il box CAN confermato e Cambia box CAN, che apre le stesse schede), DIAGNOSTICA "
                    + "(Condividi diagnostica, Mostra registro, Registra dati dell'auto), AGGIORNAMENTI (la ricerca "
                    + "di aggiornamenti e il Programma beta), BETA e LINGUA (Quella del sistema segue la lingua "
                    + "dell'autoradio; oppure scegline una delle sette dell'app).",
                    "Abre-se com a roda dentada no topo do ecrã principal. Os grupos, os mais usados primeiro: "
                    + "AUTOMÁTICO (Desligar ao arrancar o motor, Arranque em segundo plano), O SEU CARRO (o carro que "
                    + "o rádio indica, a caixa CAN confirmada e Mudar caixa CAN, que abre os mesmos cartões), "
                    + "DIAGNÓSTICOS (Partilhar diagnósticos, Ver registo, Registar dados do carro), ATUALIZAÇÕES (a "
                    + "procura de atualizações e o Programa beta), BETA e IDIOMA (A do sistema segue o idioma do "
                    + "rádio; ou escolha um dos sete da app)."},

            // Engine start
            {"The car turns stop-start on at every engine start. With this on, the app sends one switch after each "
                    + "engine start, which turns it off. Turn it on or off on the main screen, or in Settings under "
                    + "AUTOMATIC.",
                    "El cotxe activa l'Stop & Start a cada arrencada del motor. Amb això activat, l'aplicació envia "
                    + "una ordre després de cada arrencada, que el desactiva. Activa-ho o desactiva-ho a la pantalla "
                    + "principal, o a Configuració dins d'AUTOMÀTIC.",
                    "El coche activa el Stop & Start en cada arranque del motor. Con esto activado, la aplicación "
                    + "envía una orden tras cada arranque, que lo desactiva. Actívalo o desactívalo en la pantalla "
                    + "principal, o en Ajustes dentro de AUTOMÁTICO.",
                    "Le véhicule active le Stop & Start à chaque démarrage du moteur. Avec ce réglage actif, "
                    + "l'application envoie une commande après chaque démarrage, ce qui le désactive. Activez-le ou "
                    + "désactivez-le sur l'écran principal, ou dans Réglages sous AUTOMATIQUE.",
                    "Das Auto schaltet Stop & Start bei jedem Motorstart ein. Ist dies an, sendet die App nach jedem "
                    + "Motorstart einen Schaltbefehl, der es ausschaltet. Schalten Sie es auf dem Hauptbildschirm "
                    + "oder in den Einstellungen unter AUTOMATIK ein oder aus.",
                    "L'auto attiva lo Stop & Start a ogni avvio del motore. Con questa opzione attiva, l'app invia un "
                    + "comando dopo ogni avvio, che lo disattiva. Attivala o disattivala nella schermata principale, o "
                    + "nelle Impostazioni sotto AUTOMATICO.",
                    "O carro liga o Stop & Start em cada arranque do motor. Com isto ligado, a app envia um comando "
                    + "após cada arranque, que o desliga. Ligue ou desligue no ecrã principal, ou nas Definições em "
                    + "AUTOMÁTICO."},
            {"When it sends", "Quan envia", "Cuándo envía", "Quand elle envoie", "Wann gesendet wird", "Quando invia",
                    "Quando envia"},
            {"Once the engine runs: a battery reading of 13.0 V or more, at least 5 seconds after the start. One switch "
                    + "per engine start, and none if you already switched from the screen since that start. Nothing "
                    + "is sent if the engine is not seen running within 3 minutes.",
                    "Quan el motor funciona: una lectura de bateria de 13,0 V o més, almenys 5 segons després de "
                    + "l'arrencada. Una ordre per arrencada, i cap si ja has commutat des de la pantalla des "
                    + "d'aquella arrencada. No s'envia res si no es veu el motor en marxa en 3 minuts.",
                    "Cuando el motor funciona: una lectura de batería de 13,0 V o más, al menos 5 segundos después "
                    + "del arranque. Una orden por arranque, y ninguna si ya cambiaste desde la pantalla desde ese "
                    + "arranque. No se envía nada si no se ve el motor en marcha en 3 minutos.",
                    "Une fois le moteur tournant : une tension de batterie de 13,0 V ou plus, au moins 5 secondes "
                    + "après le démarrage. Une commande par démarrage, et aucune si vous avez déjà basculé depuis "
                    + "l'écran depuis ce démarrage. Rien n'est envoyé si le moteur n'est pas vu tourner dans les 3 "
                    + "minutes.",
                    "Sobald der Motor läuft: eine Batteriespannung von 13,0 V oder mehr, mindestens 5 Sekunden nach "
                    + "dem Start. Ein Schaltbefehl pro Motorstart, und keiner, wenn Sie seit diesem Start schon am "
                    + "Bildschirm umgeschaltet haben. Es wird nichts gesendet, wenn der Motor nicht innerhalb von 3 "
                    + "Minuten laufend erkannt wird.",
                    "Quando il motore gira: una lettura della batteria di 13,0 V o più, almeno 5 secondi dopo "
                    + "l'avvio. Un comando per avvio, e nessuno se hai già commutato dallo schermo dopo quell'avvio. "
                    + "Non viene inviato nulla se il motore non risulta acceso entro 3 minuti.",
                    "Quando o motor trabalha: uma leitura da bateria de 13,0 V ou mais, pelo menos 5 segundos após o "
                    + "arranque. Um comando por arranque, e nenhum se já alternou no ecrã desde esse arranque. Nada é "
                    + "enviado se o motor não for visto a trabalhar em 3 minutos."},
            {"The app must be running", "L'aplicació ha d'estar en marxa", "La aplicación debe estar en marcha",
                    "L'application doit être lancée", "Die App muss laufen", "L'app deve essere in esecuzione",
                    "A app tem de estar a correr"},
            {"The head unit stops the app at ignition off. At ignition on it reopens only the app that was on screen. "
                    + "Leave this app on screen, or turn Background start on.",
                    "La ràdio atura l'aplicació en treure el contacte. En posar-lo, només torna a obrir l'aplicació "
                    + "que hi havia a la pantalla. Deixa aquesta aplicació a la pantalla, o activa Inici en segon pla.",
                    "La radio detiene la aplicación al quitar el contacto. Al darlo, solo vuelve a abrir la "
                    + "aplicación que estaba en pantalla. Deja esta aplicación en pantalla, o activa Inicio en "
                    + "segundo plano.",
                    "L'autoradio arrête l'application à la coupure du contact. À la mise du contact, il ne rouvre que "
                    + "l'application qui était à l'écran. Laissez cette application à l'écran, ou activez Démarrage "
                    + "en arrière-plan.",
                    "Das Radio beendet die App bei Zündung aus. Bei Zündung an öffnet es nur die App wieder, die zu "
                    + "sehen war. Lassen Sie diese App auf dem Bildschirm, oder schalten Sie Start im Hintergrund ein.",
                    "L'autoradio chiude l'app allo spegnimento. All'accensione riapre solo l'app che era sullo "
                    + "schermo. Lascia questa app sullo schermo, o attiva Avvio in background.",
                    "O rádio para a app ao desligar a ignição. Ao ligar, só volta a abrir a app que estava no ecrã. "
                    + "Deixe esta app no ecrã, ou ligue Arranque em segundo plano."},
            {"The notification", "La notificació", "La notificación", "La notification", "Die Benachrichtigung",
                    "La notifica", "A notificação"},
            {"While it is on, a background service follows the ignition and shows a silent notification, \"Watching "
                    + "for engine start\".",
                    "Mentre està activat, un servei en segon pla segueix el contacte i mostra una notificació "
                    + "silenciosa, «Esperant l'arrencada del motor».",
                    "Mientras está activado, un servicio en segundo plano sigue el contacto y muestra una notificación "
                    + "silenciosa, «Esperando el arranque del motor».",
                    "Tant qu'il est actif, un service en arrière-plan suit le contact et affiche une notification "
                    + "silencieuse, « En attente du démarrage du moteur ».",
                    "Solange es an ist, folgt ein Hintergrunddienst der Zündung und zeigt eine stille "
                    + "Benachrichtigung, „Wartet auf den Motorstart“.",
                    "Finché è attivo, un servizio in background segue l'accensione e mostra una notifica silenziosa, "
                    + "«In attesa dell'avvio del motore».",
                    "Enquanto está ligado, um serviço em segundo plano segue a ignição e mostra uma notificação "
                    + "silenciosa, «À espera do arranque do motor»."},
            {"A battery charger", "Un carregador de bateria", "Un cargador de batería", "Un chargeur de batterie",
                    "Ein Batterieladegerät", "Un caricabatterie", "Um carregador de bateria"},
            {"A charger that holds the battery at 13.0 V or more with the engine off can make the app send one switch "
                    + "it should not.",
                    "Un carregador que manté la bateria a 13,0 V o més amb el motor apagat pot fer que l'aplicació "
                    + "enviï una ordre que no toca.",
                    "Un cargador que mantiene la batería a 13,0 V o más con el motor apagado puede hacer que la "
                    + "aplicación envíe una orden que no debe.",
                    "Un chargeur qui maintient la batterie à 13,0 V ou plus moteur coupé peut faire envoyer à "
                    + "l'application une commande qu'elle ne devrait pas.",
                    "Ein Ladegerät, das die Batterie bei stehendem Motor auf 13,0 V oder mehr hält, kann die App "
                    + "einen Schaltbefehl senden lassen, den sie nicht senden sollte.",
                    "Un caricatore che tiene la batteria a 13,0 V o più a motore spento può far inviare all'app un "
                    + "comando che non dovrebbe.",
                    "Um carregador que mantém a bateria a 13,0 V ou mais com o motor desligado pode fazer a app "
                    + "enviar um comando que não devia."},
            {"The switch could not be sent: the head unit refused it, or there was no link to the car within 30 "
                    + "seconds. It is not tried again until the next engine start. The panel stays until you switch "
                    + "from the screen; Switch now sends one.",
                    "No s'ha pogut enviar l'ordre: la ràdio l'ha rebutjada, o no hi ha hagut enllaç amb el cotxe en "
                    + "30 segons. No es torna a provar fins a la propera arrencada. El plafó es queda fins que "
                    + "commutis des de la pantalla; Commuta ara n'envia una.",
                    "No se pudo enviar la orden: la radio la rechazó, o no hubo enlace con el coche en 30 segundos. "
                    + "No se vuelve a intentar hasta el próximo arranque. El panel se queda hasta que cambies desde la "
                    + "pantalla; Cambiar ahora envía una.",
                    "La commande n'a pas pu être envoyée : l'autoradio l'a refusée, ou il n'y avait pas de liaison "
                    + "avec le véhicule dans les 30 secondes. Elle n'est pas retentée avant le prochain démarrage. Le "
                    + "panneau reste jusqu'à ce que vous basculiez depuis l'écran ; Basculer maintenant en envoie une.",
                    "Der Befehl konnte nicht gesendet werden: Das Radio hat ihn abgelehnt, oder es gab innerhalb von "
                    + "30 Sekunden keine Verbindung zum Auto. Bis zum nächsten Motorstart wird es nicht erneut "
                    + "versucht. Das Feld bleibt, bis Sie am Bildschirm umschalten; Jetzt umschalten sendet einen.",
                    "Il comando non è stato inviato: l'autoradio l'ha rifiutato, o non c'era collegamento con l'auto "
                    + "entro 30 secondi. Non viene ritentato fino al prossimo avvio. Il pannello resta finché non "
                    + "commuti dallo schermo; Commuta ora ne invia uno.",
                    "O comando não pôde ser enviado: o rádio recusou-o, ou não houve ligação ao carro em 30 segundos. "
                    + "Não volta a ser tentado até ao próximo arranque. O painel fica até alternar no ecrã; Alternar "
                    + "agora envia um."},

            // This head unit
            {"This head unit", "Aquesta ràdio", "Esta radio", "Cet autoradio", "Dieses Radio", "Questa autoradio",
                    "Este rádio"},
            {"App version", "Versió de l'aplicació", "Versión de la aplicación", "Version de l'application",
                    "App-Version", "Versione dell'app", "Versão da app"},
            {"Model", "Model", "Modelo", "Modèle", "Modell", "Modello", "Modelo"},
            {"Display", "Pantalla", "Pantalla", "Écran", "Bildschirm", "Schermo", "Ecrã"},

            // Nothing changes in the car
            {"Nothing changes in the car", "Al cotxe no hi canvia res", "En el coche no cambia nada",
                    "Rien ne change dans le véhicule", "Am Auto ändert sich nichts", "Nell'auto non cambia nulla",
                    "Nada muda no carro"},
            {"The app changes nothing in the car: no coding and no wiring. It sends the command the car's own settings "
                    + "menu sends. Turn Switch off at engine start off, or uninstall the app, and the car behaves as it "
                    + "left the factory.",
                    "L'aplicació no canvia res al cotxe: ni codificació ni cablejat. Envia l'ordre que envia el menú "
                    + "de configuració del mateix cotxe. Desactiva Desactiva en arrencar el motor, o desinstal·la "
                    + "l'aplicació, i el cotxe es comporta com quan va sortir de fàbrica.",
                    "La aplicación no cambia nada en el coche: ni codificación ni cableado. Envía la orden que envía "
                    + "el menú de ajustes del propio coche. Desactiva Desactivar al arrancar el motor, o desinstala la "
                    + "aplicación, y el coche se comporta como salió de fábrica.",
                    "L'application ne change rien au véhicule : ni codage ni câblage. Elle envoie la commande "
                    + "qu'envoie le menu de réglages du véhicule. Désactivez Désactiver au démarrage du moteur, ou "
                    + "désinstallez l'application, et le véhicule se comporte comme à sa sortie d'usine.",
                    "Die App ändert nichts am Auto: keine Codierung und keine Verkabelung. Sie sendet den Befehl, den "
                    + "das Einstellungsmenü des Autos selbst sendet. Schalten Sie Beim Motorstart ausschalten aus "
                    + "oder deinstallieren Sie die App, und das Auto verhält sich wie ab Werk.",
                    "L'app non cambia nulla nell'auto: niente codifica e niente cablaggio. Invia il comando che invia "
                    + "il menu impostazioni dell'auto stessa. Disattiva Disattiva all'avvio del motore, o disinstalla "
                    + "l'app, e l'auto si comporta come uscita di fabbrica.",
                    "A app não muda nada no carro: sem codificação e sem cablagem. Envia o comando que o menu de "
                    + "definições do próprio carro envia. Desligue Desligar ao arrancar o motor, ou desinstale a app, "
                    + "e o carro comporta-se como saiu de fábrica."},

            // What Share diagnostics sends
            {"What Share diagnostics sends", "Què envia Comparteix diagnòstics", "Qué envía Compartir diagnósticos",
                    "Ce qu'envoie Partager les diagnostics", "Was Diagnose teilen sendet",
                    "Cosa invia Condividi diagnostica", "O que Partilhar diagnósticos envia"},
            {"Nothing is sent before you answer the question in the first start, and nothing while the switch is off.",
                    "No s'envia res abans que responguis la pregunta del primer inici, ni res mentre l'interruptor "
                    + "està desactivat.",
                    "No se envía nada antes de que respondas la pregunta del primer inicio, ni nada mientras el "
                    + "interruptor está desactivado.",
                    "Rien n'est envoyé avant votre réponse à la question du premier démarrage, et rien tant que le "
                    + "réglage est désactivé.",
                    "Vor Ihrer Antwort auf die Frage beim ersten Start wird nichts gesendet, und nichts, solange der "
                    + "Schalter aus ist.",
                    "Non viene inviato nulla prima che tu risponda alla domanda del primo avvio, e nulla mentre "
                    + "l'interruttore è disattivato.",
                    "Nada é enviado antes de responder à pergunta do primeiro arranque, e nada enquanto o "
                    + "interruptor estiver desligado."},
            {"With each log line", "Amb cada línia del registre", "Con cada línea del registro",
                    "Avec chaque ligne du journal", "Mit jeder Protokollzeile", "Con ogni riga del registro",
                    "Com cada linha do registo"},
            {"The line itself, the app version, the Android SDK level, the head unit's model name and a random id made "
                    + "for this install. The id is not tied to you or to the vehicle.",
                    "La mateixa línia, la versió de l'aplicació, el nivell d'SDK d'Android, el nom del model de la "
                    + "ràdio i un identificador aleatori creat per a aquesta instal·lació. L'identificador no està "
                    + "lligat a tu ni al vehicle.",
                    "La propia línea, la versión de la aplicación, el nivel de SDK de Android, el nombre del modelo de "
                    + "la radio y un identificador aleatorio creado para esta instalación. El identificador no está "
                    + "ligado a ti ni al vehículo.",
                    "La ligne elle-même, la version de l'application, le niveau de SDK Android, le nom du modèle de "
                    + "l'autoradio et un identifiant aléatoire créé pour cette installation. L'identifiant n'est lié "
                    + "ni à vous ni au véhicule.",
                    "Die Zeile selbst, die App-Version, die Android-SDK-Stufe, der Modellname des Radios und eine für "
                    + "diese Installation erzeugte zufällige ID. Die ID ist weder mit Ihnen noch mit dem Fahrzeug "
                    + "verknüpft.",
                    "La riga stessa, la versione dell'app, il livello SDK di Android, il nome del modello "
                    + "dell'autoradio e un ID casuale creato per questa installazione. L'ID non è legato a te né al "
                    + "veicolo.",
                    "A própria linha, a versão da app, o nível de SDK do Android, o nome do modelo do rádio e um ID "
                    + "aleatório criado para esta instalação. O ID não está ligado a si nem ao veículo."},
            {"With Record car data on", "Amb Registra dades del cotxe activat", "Con Registrar datos del coche activado",
                    "Avec Enregistrer les données du véhicule activé", "Mit Fahrzeugdaten aufzeichnen an",
                    "Con Registra dati dell'auto attivo", "Com Registar dados do carro ligado"},
            {"The log, and so what is sent, also holds raw car data that may include vehicle details.",
                    "El registre, i per tant el que s'envia, també conté dades en brut del cotxe que poden incloure "
                    + "detalls del vehicle.",
                    "El registro, y por tanto lo que se envía, también contiene datos sin procesar del coche que "
                    + "pueden incluir detalles del vehículo.",
                    "Le journal, et donc ce qui est envoyé, contient aussi des données brutes du véhicule qui peuvent "
                    + "inclure des informations sur le véhicule.",
                    "Das Protokoll, und damit das Gesendete, enthält auch Fahrzeug-Rohdaten, die Angaben zum "
                    + "Fahrzeug enthalten können.",
                    "Il registro, e quindi ciò che viene inviato, contiene anche dati grezzi dell'auto che possono "
                    + "includere dettagli del veicolo.",
                    "O registo, e portanto o que é enviado, contém também dados brutos do carro que podem incluir "
                    + "detalhes do veículo."},
            {"Switching it off", "Si el desactives", "Al desactivarlo", "En le désactivant", "Beim Ausschalten",
                    "Disattivandolo", "Ao desligar"},
            {"Discards the lines not sent yet and forgets the random id.",
                    "Descarta les línies encara no enviades i oblida l'identificador aleatori.",
                    "Descarta las líneas aún no enviadas y olvida el identificador aleatorio.",
                    "Supprime les lignes pas encore envoyées et oublie l'identifiant aléatoire.",
                    "Verwirft die noch nicht gesendeten Zeilen und vergisst die zufällige ID.",
                    "Scarta le righe non ancora inviate e dimentica l'ID casuale.",
                    "Descarta as linhas ainda não enviadas e esquece o ID aleatório."},

            // The log
            {"The log", "El registre", "El registro", "Le journal", "Das Protokoll", "Il registro", "O registo"},
            {"The commands sent, the car's status frames, what the automatic switch saw and did, the assumed state, "
                    + "boot, screen, shutdown and network events, and errors.",
                    "Les ordres enviades, les trames d'estat del cotxe, el que el canvi automàtic ha vist i fet, "
                    + "l'estat suposat, els esdeveniments d'arrencada, pantalla, apagada i xarxa, i els errors.",
                    "Las órdenes enviadas, las tramas de estado del coche, lo que el cambio automático vio e hizo, el "
                    + "estado supuesto, los eventos de arranque, pantalla, apagado y red, y los errores.",
                    "Les commandes envoyées, les trames d'état du véhicule, ce que la commande automatique a vu et "
                    + "fait, l'état supposé, les événements de démarrage, d'écran, d'arrêt et de réseau, et les "
                    + "erreurs.",
                    "Die gesendeten Befehle, die Statusrahmen des Autos, was das automatische Umschalten gesehen und "
                    + "getan hat, der angenommene Zustand, Start-, Bildschirm-, Abschalt- und Netzwerkereignisse "
                    + "sowie Fehler.",
                    "I comandi inviati, i frame di stato dell'auto, ciò che il comando automatico ha visto e fatto, "
                    + "lo stato presunto, gli eventi di avvio, schermo, spegnimento e rete, e gli errori.",
                    "Os comandos enviados, as tramas de estado do carro, o que o comando automático viu e fez, o "
                    + "estado presumido, os eventos de arranque, ecrã, encerramento e rede, e os erros."},
            {"In Settings, under DIAGNOSTICS. Opens the last 200 lines, the newest at the bottom. It follows new lines "
                    + "while you are at the bottom. Lines about a failure or an error are amber.",
                    "A Configuració, dins de DIAGNÒSTICS. Obre les últimes 200 línies, les més noves a baix. Segueix "
                    + "les línies noves mentre ets a baix de tot. Les línies sobre una fallada o un error són ambre.",
                    "En Ajustes, dentro de DIAGNÓSTICOS. Abre las últimas 200 líneas, las más nuevas abajo. Sigue las "
                    + "líneas nuevas mientras estás abajo del todo. Las líneas sobre un fallo o un error son ámbar.",
                    "Dans Réglages, sous DIAGNOSTICS. Ouvre les 200 dernières lignes, les plus récentes en bas. Il "
                    + "suit les nouvelles lignes tant que vous êtes en bas. Les lignes sur un échec ou une erreur "
                    + "sont ambre.",
                    "In den Einstellungen unter DIAGNOSE. Öffnet die letzten 200 Zeilen, die neuesten unten. Es folgt "
                    + "neuen Zeilen, solange Sie unten sind. Zeilen zu einem Fehlschlag oder Fehler sind "
                    + "bernsteinfarben.",
                    "Nelle Impostazioni, sotto DIAGNOSTICA. Apre le ultime 200 righe, le più recenti in basso. Segue "
                    + "le nuove righe finché sei in fondo. Le righe su un errore o un problema sono in ambra.",
                    "Nas Definições, em DIAGNÓSTICOS. Abre as últimas 200 linhas, as mais recentes em baixo. Segue as "
                    + "linhas novas enquanto estiver no fundo. As linhas sobre uma falha ou um erro ficam a âmbar."},
            {"On the Log screen. Sends the whole log as a .txt file to an app you pick, for example Bluetooth or Quick "
                    + "Share to your phone. Nothing leaves the head unit without this tap or the next one.",
                    "A la pantalla Registre. Envia tot el registre com a fitxer .txt a l'aplicació que triïs, per "
                    + "exemple Bluetooth o Quick Share al teu mòbil. Res no surt de la ràdio sense aquest toc o el "
                    + "següent.",
                    "En la pantalla Registro. Envía todo el registro como archivo .txt a la aplicación que elijas, por "
                    + "ejemplo Bluetooth o Quick Share a tu móvil. Nada sale de la radio sin este toque o el siguiente.",
                    "Sur l'écran Journal. Envoie tout le journal sous forme de fichier .txt à l'application de votre "
                    + "choix, par exemple Bluetooth ou Quick Share vers votre téléphone. Rien ne quitte l'autoradio "
                    + "sans ce toucher ou le suivant.",
                    "Auf dem Protokoll-Bildschirm. Sendet das ganze Protokoll als .txt-Datei an eine App Ihrer Wahl, "
                    + "zum Beispiel per Bluetooth oder Quick Share an Ihr Handy. Ohne dieses Tippen oder das nächste "
                    + "verlässt nichts das Radio.",
                    "Nella schermata Registro. Invia tutto il registro come file .txt a un'app che scegli, per esempio "
                    + "Bluetooth o Quick Share al tuo telefono. Nulla lascia l'autoradio senza questo tocco o il "
                    + "prossimo.",
                    "No ecrã Registo. Envia todo o registo como ficheiro .txt para uma app à sua escolha, por exemplo "
                    + "Bluetooth ou Quick Share para o seu telemóvel. Nada sai do autorrádio sem este toque ou o "
                    + "seguinte."},
            {"On the Log screen, Android 10 and later. Writes the whole log to Download/nostartstop-<date>-<time>.log "
                    + "on the head unit's storage. Lines about a failure have an amber bar beside them.",
                    "A la pantalla Registre, Android 10 i posteriors. Escriu tot el registre a "
                    + "Download/nostartstop-<data>-<hora>.log a l'emmagatzematge de la ràdio. Les línies sobre una "
                    + "fallada tenen una barra ambre al costat.",
                    "En la pantalla Registro, Android 10 y posteriores. Escribe todo el registro en "
                    + "Download/nostartstop-<fecha>-<hora>.log en el almacenamiento de la radio. Las líneas sobre un "
                    + "fallo tienen una barra ámbar al lado.",
                    "Sur l'écran Journal, Android 10 et versions ultérieures. Écrit tout le journal dans "
                    + "Download/nostartstop-<date>-<heure>.log sur le stockage de l'autoradio. Les lignes sur un "
                    + "échec ont une barre ambre à côté.",
                    "Auf dem Protokoll-Bildschirm, ab Android 10. Schreibt das ganze Protokoll nach "
                    + "Download/nostartstop-<Datum>-<Uhrzeit>.log in den Speicher des Radios. Zeilen zu einem "
                    + "Fehlschlag haben daneben einen bernsteinfarbenen Balken.",
                    "Nella schermata Registro, Android 10 e successivi. Scrive tutto il registro in "
                    + "Download/nostartstop-<data>-<ora>.log nella memoria dell'autoradio. Le righe su un errore "
                    + "hanno una barra ambra accanto.",
                    "No ecrã Registo, Android 10 e posteriores. Escreve todo o registo em "
                    + "Download/nostartstop-<data>-<hora>.log no armazenamento do rádio. As linhas sobre uma falha "
                    + "têm uma barra âmbar ao lado."},
            {"In Settings, under Record car data, while it is on. Tap an action just before you do it, then Done just "
                    + "after: the log gets a mark start and a mark done line, so the car data around them can be "
                    + "matched to the action. One action at a time; one not marked done within 60 seconds ends by "
                    + "itself. Turning the key off stops the head unit, so Stop the engine needs no Done. Something "
                    + "else takes a short note.",
                    "A Configuració, sota Registra dades del cotxe, mentre està activat. Toca una acció just abans "
                    + "de fer-la i Fet just després: el registre rep una línia mark start i una mark done, perquè les "
                    + "dades del cotxe del voltant es puguin relacionar amb l'acció. Una acció cada vegada; si no es "
                    + "marca Fet en 60 segons, acaba sola. Treure la clau atura la ràdio, així que Aturar el motor no "
                    + "necessita Fet. Una altra cosa admet una nota curta.",
                    "En Ajustes, bajo Registrar datos del coche, mientras está activado. Toca una acción justo antes "
                    + "de hacerla y Hecho justo después: el registro recibe una línea mark start y una mark done, para "
                    + "relacionar los datos del coche de alrededor con la acción. Una acción cada vez; si no se marca "
                    + "Hecho en 60 segundos, termina sola. Quitar la llave apaga la radio, así que Parar el motor no "
                    + "necesita Hecho. Otra cosa admite una nota corta.",
                    "Dans Réglages, sous Enregistrer les données du véhicule, quand il est activé. Touchez une action "
                    + "juste avant de la faire, puis Terminé juste après : le journal reçoit une ligne mark start et "
                    + "une mark done, pour relier les données du véhicule autour à l'action. Une action à la fois ; "
                    + "sans Terminé dans les 60 secondes, elle se termine seule. Couper le contact éteint l'autoradio, "
                    + "donc Couper le moteur n'a pas besoin de Terminé. Autre chose accepte une courte note.",
                    "In den Einstellungen unter Fahrzeugdaten aufzeichnen, solange es an ist. Tippen Sie kurz vor "
                    + "einer Aktion auf sie und gleich danach auf Fertig: Das Protokoll erhält eine Zeile mark start "
                    + "und eine mark done, damit die Fahrzeugdaten davor und danach der Aktion zugeordnet werden können. "
                    + "Eine Aktion nach der anderen; ohne Fertig endet sie nach 60 Sekunden von selbst. Zündung aus "
                    + "schaltet das Radio ab, daher braucht Motor abstellen kein Fertig. Etwas anderes nimmt eine "
                    + "kurze Notiz.",
                    "In Impostazioni, sotto Registra dati dell'auto, quando è attivo. Tocca un'azione subito prima di "
                    + "farla e Fatto subito dopo: il registro riceve una riga mark start e una mark done, così i dati "
                    + "dell'auto intorno si possono collegare all'azione. Un'azione alla volta; senza Fatto entro 60 "
                    + "secondi finisce da sola. Togliere la chiave spegne l'autoradio, quindi Spegnere il motore non "
                    + "richiede Fatto. Altro accetta una breve nota.",
                    "Nas Definições, em Registar dados do carro, enquanto está ligado. Toque numa ação mesmo antes de "
                    + "a fazer e em Feito logo depois: o registo recebe uma linha mark start e uma mark done, para "
                    + "relacionar os dados do carro à volta com a ação. Uma ação de cada vez; sem Feito em 60 "
                    + "segundos, termina sozinha. Desligar a chave desliga o rádio, por isso Desligar o motor não "
                    + "precisa de Feito. Outra coisa aceita uma nota curta."},
            {"Off by default. Also logs the raw frames from the car, engine and vehicle speed, battery voltage and the "
                    + "head unit's identity. This may include vehicle details such as the VIN. Leave it off unless you "
                    + "are asked for it.",
                    "Desactivat per defecte. També desa les trames en brut del cotxe, el règim del motor i la "
                    + "velocitat, la tensió de la bateria i la identitat de la ràdio. Pot incloure detalls del "
                    + "vehicle com el número de bastidor (VIN). Deixa-ho desactivat tret que t'ho demanin.",
                    "Desactivado por defecto. También guarda las tramas sin procesar del coche, las revoluciones del "
                    + "motor y la velocidad, la tensión de la batería y la identidad de la radio. Puede incluir "
                    + "detalles del vehículo como el número de bastidor (VIN). Déjalo desactivado salvo que te lo "
                    + "pidan.",
                    "Désactivé par défaut. Enregistre aussi les trames brutes du véhicule, le régime moteur et la "
                    + "vitesse, la tension de la batterie et l'identité de l'autoradio. Cela peut inclure des "
                    + "informations sur le véhicule comme le numéro VIN. Laissez-le désactivé sauf si on vous le "
                    + "demande.",
                    "Standardmäßig aus. Protokolliert zusätzlich die Rohrahmen des Autos, Motordrehzahl und "
                    + "Geschwindigkeit, Batteriespannung und die Kennung des Radios. Das kann Angaben zum Fahrzeug "
                    + "wie die FIN (VIN) enthalten. Lassen Sie es aus, wenn Sie nicht darum gebeten werden.",
                    "Disattivato di default. Registra anche i frame grezzi dell'auto, i giri del motore e la "
                    + "velocità, la tensione della batteria e l'identità dell'autoradio. Può includere dettagli del "
                    + "veicolo come il numero di telaio (VIN). Lascialo disattivato a meno che non ti venga chiesto.",
                    "Desligado por omissão. Regista também as tramas brutas do carro, a rotação do motor e a "
                    + "velocidade, a tensão da bateria e a identidade do rádio. Pode incluir detalhes do veículo como "
                    + "o número de chassis (VIN). Deixe desligado a não ser que lho peçam."},
            {"Off by default, in Settings under BETA. Some head units block the link to the car for apps that are not "
                    + "part of the system, and the main screen says NOT CONNECTED. This asks Android to lift that "
                    + "block for this app only; the panel's Try Beta button opens it. The log says if it failed.",
                    "Desactivat per defecte, a Configuració dins de BETA. Algunes ràdios bloquegen l'enllaç amb el "
                    + "cotxe a les aplicacions que no formen part del sistema, i la pantalla principal diu NO "
                    + "CONNECTAT. Això demana a Android que tregui aquest bloqueig només per a aquesta aplicació; el "
                    + "botó Prova Beta del plafó l'obre. El registre diu si ha fallat.",
                    "Desactivado por defecto, en Ajustes dentro de BETA. Algunas radios bloquean el enlace con el "
                    + "coche a las aplicaciones que no forman parte del sistema, y la pantalla principal dice NO "
                    + "CONECTADO. Esto pide a Android que quite ese bloqueo solo para esta aplicación; el botón "
                    + "Probar Beta del panel lo abre. El registro dice si falló.",
                    "Désactivé par défaut, dans Réglages sous BÊTA. Certains autoradios bloquent la liaison avec le "
                    + "véhicule pour les applications qui ne font pas partie du système, et l'écran principal indique "
                    + "NON CONNECTÉ. Ceci demande à Android de lever ce blocage pour cette application seulement ; le "
                    + "bouton Essayer Bêta du panneau l'ouvre. Le journal indique en cas d'échec.",
                    "Standardmäßig aus, in den Einstellungen unter BETA. Manche Radios sperren die Verbindung zum Auto "
                    + "für Apps, die nicht zum System gehören, und der Hauptbildschirm zeigt NICHT VERBUNDEN. Dies "
                    + "bittet Android, diese Sperre nur für diese App aufzuheben; die Taste Beta testen im Feld öffnet "
                    + "es. Das Protokoll sagt, ob es fehlgeschlagen ist.",
                    "Disattivato di default, nelle Impostazioni sotto BETA. Alcune autoradio bloccano il collegamento "
                    + "con l'auto per le app che non fanno parte del sistema, e la schermata principale dice NON "
                    + "CONNESSO. Questo chiede ad Android di togliere il blocco solo per questa app; il pulsante Prova "
                    + "Beta del pannello lo apre. Il registro dice se non è riuscito.",
                    "Desligado por omissão, nas Definições em BETA. Alguns rádios bloqueiam a ligação ao carro para "
                    + "apps que não fazem parte do sistema, e o ecrã principal diz NÃO LIGADO. Isto pede ao Android "
                    + "que levante esse bloqueio só para esta app; o botão Experimentar Beta do painel abre-o. O "
                    + "registo diz se falhou."},
            {"Beta builds only, off by default. For an FYT or Microntek CAN box where the head unit gives no engine "
                    + "speed: the engine is taken as running 15 s after ignition on. A switch sent before the engine "
                    + "runs is undone by the start.",
                    "Només a les versions beta, desactivat per defecte. Per a una caixa CAN FYT o Microntek on la "
                    + "ràdio no dona el règim del motor: es considera que el motor funciona 15 s després de posar el "
                    + "contacte. Una ordre enviada abans que el motor funcioni la desfà l'arrencada.",
                    "Solo en las versiones beta, desactivado por defecto. Para una caja CAN FYT o Microntek donde la "
                    + "radio no da las revoluciones del motor: se da el motor por arrancado 15 s después de dar el "
                    + "contacto. Una orden enviada antes de que el motor funcione la deshace el arranque.",
                    "Versions bêta uniquement, désactivé par défaut. Pour un boîtier CAN FYT ou Microntek dont "
                    + "l'autoradio ne donne pas le régime moteur : le moteur est considéré comme tournant 15 s après "
                    + "la mise du contact. Une commande envoyée avant que le moteur tourne est annulée par le "
                    + "démarrage.",
                    "Nur in Beta-Versionen, standardmäßig aus. Für eine FYT- oder Microntek-CAN-Box, bei der das "
                    + "Radio keine Motordrehzahl liefert: Der Motor gilt 15 s nach Zündung an als laufend. Ein vor dem "
                    + "Laufen des Motors gesendeter Befehl wird durch den Start rückgängig gemacht.",
                    "Solo nelle versioni beta, disattivato di default. Per un box CAN FYT o Microntek in cui "
                    + "l'autoradio non fornisce i giri del motore: il motore si considera acceso 15 s dopo "
                    + "l'accensione. Un comando inviato prima che il motore giri viene annullato dall'avvio.",
                    "Só nas versões beta, desligado por omissão. Para uma caixa CAN FYT ou Microntek em que o rádio "
                    + "não dá a rotação do motor: o motor é dado como a trabalhar 15 s após ligar a ignição. Um "
                    + "comando enviado antes de o motor trabalhar é desfeito pelo arranque."},
            {"The file", "El fitxer", "El archivo", "Le fichier", "Die Datei", "Il file", "O ficheiro"},
            {"Kept in the app's private storage, which other apps and the file manager cannot read. Use Share, or Save "
                    + "to Download and then copy that file to a pendrive.",
                    "Es guarda a l'emmagatzematge privat de l'aplicació, que altres aplicacions i el gestor de "
                    + "fitxers no poden llegir. Fes servir Comparteix, o Desa a Download i després copia aquest fitxer "
                    + "a un llapis USB.",
                    "Se guarda en el almacenamiento privado de la aplicación, que otras aplicaciones y el gestor de "
                    + "archivos no pueden leer. Usa Compartir, o Guardar en Download y luego copia ese archivo a un "
                    + "pendrive.",
                    "Conservé dans le stockage privé de l'application, que les autres applications et le gestionnaire "
                    + "de fichiers ne peuvent pas lire. Utilisez Partager, ou Enregistrer dans Download puis copiez "
                    + "ce fichier sur une clé USB.",
                    "Liegt im privaten Speicher der App, den andere Apps und der Dateimanager nicht lesen können. "
                    + "Nutzen Sie Teilen, oder In Download speichern und kopieren Sie die Datei dann auf einen "
                    + "USB-Stick.",
                    "Conservato nella memoria privata dell'app, che le altre app e il file manager non possono "
                    + "leggere. Usa Condividi, oppure Salva in Download e poi copia quel file su una chiavetta USB.",
                    "Guardado no armazenamento privado da app, que outras apps e o gestor de ficheiros não conseguem "
                    + "ler. Use Partilhar, ou Guardar em Download e depois copie esse ficheiro para uma pen USB."},

            // Updates
            {"In Settings. Needs a network. It turns into Install vX.Y.Z when a newer release exists, or says Up to "
                    + "date. Tap Install; Android asks you to confirm.",
                    "A Configuració. Necessita xarxa. Es converteix en Instal·la vX.Y.Z quan hi ha una versió més "
                    + "nova, o diu Al dia. Toca Instal·la; Android et demana que confirmis.",
                    "En Ajustes. Necesita red. Se convierte en Instalar vX.Y.Z cuando hay una versión más nueva, o "
                    + "dice Actualizada. Toca Instalar; Android te pide que confirmes.",
                    "Dans Réglages. Nécessite un réseau. Devient Installer vX.Y.Z quand une version plus récente "
                    + "existe, ou indique À jour. Touchez Installer ; Android vous demande de confirmer.",
                    "In den Einstellungen. Braucht ein Netzwerk. Wird zu vX.Y.Z installieren, wenn es eine neuere "
                    + "Version gibt, oder zeigt Aktuell. Tippen Sie auf Installieren; Android bittet um Bestätigung.",
                    "Nelle Impostazioni. Serve una rete. Diventa Installa vX.Y.Z quando c'è una versione più recente, "
                    + "o dice Aggiornata. Tocca Installa; Android ti chiede di confermare.",
                    "Nas Definições. Precisa de rede. Passa a Instalar vX.Y.Z quando existe uma versão mais recente, "
                    + "ou diz Atualizada. Toque em Instalar; o Android pede-lhe que confirme."},
            {"The first time", "El primer cop", "La primera vez", "La première fois", "Beim ersten Mal", "La prima volta",
                    "A primeira vez"},
            {"Android says the app is not allowed to install unknown apps. Tap Settings, allow it for No Start-Stop, go "
                    + "back and tap Install again.",
                    "Android diu que l'aplicació no té permís per instal·lar aplicacions desconegudes. Toca "
                    + "Configuració, permet-ho per a No Start-Stop, torna enrere i toca Instal·la un altre cop.",
                    "Android dice que la aplicación no puede instalar aplicaciones desconocidas. Toca Ajustes, "
                    + "permítelo para No Start-Stop, vuelve atrás y toca Instalar otra vez.",
                    "Android indique que l'application n'est pas autorisée à installer des applications inconnues. "
                    + "Touchez Paramètres, autorisez-le pour No Start-Stop, revenez et touchez de nouveau Installer.",
                    "Android meldet, dass die App keine unbekannten Apps installieren darf. Tippen Sie auf "
                    + "Einstellungen, erlauben Sie es für No Start-Stop, gehen Sie zurück und tippen Sie erneut auf "
                    + "Installieren.",
                    "Android dice che l'app non può installare app sconosciute. Tocca Impostazioni, consentilo per No "
                    + "Start-Stop, torna indietro e tocca di nuovo Installa.",
                    "O Android diz que a app não tem permissão para instalar apps desconhecidas. Toque em "
                    + "Definições, permita para o No Start-Stop, volte atrás e toque de novo em Instalar."},
            {"About once a day and after a boot, only with a network. It shows a notification and never downloads or "
                    + "installs by itself.",
                    "Més o menys un cop al dia i després d'una arrencada, només amb xarxa. Mostra una notificació i "
                    + "mai no baixa ni instal·la res tot sol.",
                    "Más o menos una vez al día y tras un arranque, solo con red. Muestra una notificación y nunca "
                    + "descarga ni instala nada por sí sola.",
                    "Environ une fois par jour et après un redémarrage, seulement avec un réseau. Elle affiche une "
                    + "notification et ne télécharge ni n'installe jamais seule.",
                    "Etwa einmal am Tag und nach einem Neustart, nur mit Netzwerk. Zeigt eine Benachrichtigung und "
                    + "lädt oder installiert nie von selbst.",
                    "Circa una volta al giorno e dopo un riavvio, solo con una rete. Mostra una notifica e non scarica "
                    + "né installa mai da sola.",
                    "Cerca de uma vez por dia e após um arranque, só com rede. Mostra uma notificação e nunca "
                    + "transfere nem instala sozinha."},
            {"In Settings, under UPDATES. Also offers test builds, shown as vX.Y.Z beta N. Leaving does not go back: "
                    + "the beta stays until the next stable version.",
                    "A Configuració, dins d'ACTUALITZACIONS. També ofereix versions de prova, que es mostren com a "
                    + "vX.Y.Z beta N. Sortir-ne no fa tornar enrere: la beta es queda fins a la propera versió "
                    + "estable.",
                    "En Ajustes, dentro de ACTUALIZACIONES. También ofrece versiones de prueba, que se muestran como "
                    + "vX.Y.Z beta N. Salir no vuelve atrás: la beta se queda hasta la próxima versión estable.",
                    "Dans Réglages, sous MISES À JOUR. Propose aussi des versions de test, affichées vX.Y.Z beta N. "
                    + "Quitter ne revient pas en arrière : la bêta reste jusqu'à la prochaine version stable.",
                    "In den Einstellungen unter UPDATES. Bietet auch Testversionen an, angezeigt als vX.Y.Z beta N. "
                    + "Austreten macht nichts rückgängig: Die Beta bleibt bis zur nächsten stabilen Version.",
                    "Nelle Impostazioni, sotto AGGIORNAMENTI. Offre anche versioni di prova, mostrate come vX.Y.Z "
                    + "beta N. Uscire non torna indietro: la beta resta fino alla prossima versione stabile.",
                    "Nas Definições, em ATUALIZAÇÕES. Oferece também versões de teste, mostradas como vX.Y.Z beta N. "
                    + "Sair não volta atrás: a beta fica até à próxima versão estável."},
            {"After an update", "Després d'una actualització", "Después de una actualización", "Après une mise à jour",
                    "Nach einem Update", "Dopo un aggiornamento", "Depois de uma atualização"},
            {"The app closes. Open it again. Settings and the log are kept.",
                    "L'aplicació es tanca. Torna-la a obrir. La configuració i el registre es conserven.",
                    "La aplicación se cierra. Vuelve a abrirla. Los ajustes y el registro se conservan.",
                    "L'application se ferme. Rouvrez-la. Les réglages et le journal sont conservés.",
                    "Die App schließt sich. Öffnen Sie sie wieder. Einstellungen und Protokoll bleiben erhalten.",
                    "L'app si chiude. Riaprila. Le impostazioni e il registro vengono conservati.",
                    "A app fecha. Volte a abri-la. As definições e o registo mantêm-se."},

            // Background start
            {"Lets Android start the app without its screen, when the head unit powers on and after it stopped the "
                    + "app. Switch off at engine start then also works when another app was on screen.",
                    "Deixa que Android iniciï l'aplicació sense la seva pantalla, quan s'encén la ràdio i després que "
                    + "l'aturi. Així Desactiva en arrencar el motor també funciona quan hi havia una altra aplicació a "
                    + "la pantalla.",
                    "Deja que Android inicie la aplicación sin su pantalla, cuando se enciende la radio y después de "
                    + "que la detenga. Así Desactivar al arrancar el motor también funciona cuando había otra "
                    + "aplicación en pantalla.",
                    "Permet à Android de lancer l'application sans son écran, à l'allumage de l'autoradio et après "
                    + "qu'il l'a arrêtée. Désactiver au démarrage du moteur fonctionne alors aussi quand une autre "
                    + "application était à l'écran.",
                    "Lässt Android die App ohne ihren Bildschirm starten, wenn das Radio einschaltet und nachdem es "
                    + "die App beendet hat. Beim Motorstart ausschalten funktioniert dann auch, wenn eine andere App "
                    + "zu sehen war.",
                    "Permette ad Android di avviare l'app senza la sua schermata, quando l'autoradio si accende e "
                    + "dopo che l'ha chiusa. Disattiva all'avvio del motore funziona così anche se sullo schermo "
                    + "c'era un'altra app.",
                    "Deixa o Android iniciar a app sem o seu ecrã, quando o rádio liga e depois de a parar. Desligar "
                    + "ao arrancar o motor funciona assim também quando outra app estava no ecrã."},
            {"Turn it on", "Com activar-ho", "Cómo activarlo", "L'activer", "Einschalten", "Attivarlo", "Ligar"},
            {"Tap Background start in Settings, under AUTOMATIC, or in the first start. Then tap Open settings and "
                    + "allow notification access for No Start-Stop. The app reads no notification; Android starts "
                    + "apps that have this access.",
                    "Toca Inici en segon pla a Configuració, dins d'AUTOMÀTIC, o al primer inici. Després toca Obre "
                    + "la configuració i permet l'accés a les notificacions per a No Start-Stop. L'aplicació no "
                    + "llegeix cap notificació; Android inicia les aplicacions que tenen aquest accés.",
                    "Toca Inicio en segundo plano en Ajustes, dentro de AUTOMÁTICO, o en el primer inicio. Luego toca "
                    + "Abrir ajustes y permite el acceso a notificaciones para No Start-Stop. La aplicación no lee "
                    + "ninguna notificación; Android inicia las aplicaciones que tienen este acceso.",
                    "Touchez Démarrage en arrière-plan dans Réglages, sous AUTOMATIQUE, ou au premier démarrage. "
                    + "Touchez ensuite Ouvrir les paramètres et autorisez l'accès aux notifications pour No "
                    + "Start-Stop. L'application ne lit aucune notification ; Android lance les applications qui ont "
                    + "cet accès.",
                    "Tippen Sie in den Einstellungen unter AUTOMATIK oder beim ersten Start auf Start im Hintergrund. "
                    + "Tippen Sie dann auf Einstellungen öffnen und erlauben Sie No Start-Stop den "
                    + "Benachrichtigungszugriff. Die App liest keine Benachrichtigung; Android startet Apps, die "
                    + "diesen Zugriff haben.",
                    "Tocca Avvio in background nelle Impostazioni, sotto AUTOMATICO, o nel primo avvio. Poi tocca "
                    + "Apri impostazioni e consenti l'accesso alle notifiche per No Start-Stop. L'app non legge alcuna "
                    + "notifica; Android avvia le app che hanno questo accesso.",
                    "Toque em Arranque em segundo plano nas Definições, em AUTOMÁTICO, ou no primeiro arranque. "
                    + "Depois toque em Abrir definições e permita o acesso às notificações para o No Start-Stop. A "
                    + "app não lê nenhuma notificação; o Android inicia as apps que têm este acesso."},
            {"What it does then", "Què fa llavors", "Qué hace entonces", "Ce qu'elle fait ensuite", "Was dann passiert",
                    "Cosa fa poi", "O que faz depois"},
            {"A start in the background sends nothing by itself. The app sends its switch once the head unit wakes at "
                    + "the next ignition on and the engine runs, if Android kept the app running until then.",
                    "Un inici en segon pla no envia res per si sol. L'aplicació envia la seva ordre quan la ràdio es "
                    + "desperta en tornar a posar el contacte i el motor funciona, si Android ha mantingut "
                    + "l'aplicació en marxa fins llavors.",
                    "Un inicio en segundo plano no envía nada por sí solo. La aplicación envía su orden cuando la "
                    + "radio se despierta al volver a dar el contacto y el motor funciona, si Android mantuvo la "
                    + "aplicación en marcha hasta entonces.",
                    "Un démarrage en arrière-plan n'envoie rien par lui-même. L'application envoie sa commande quand "
                    + "l'autoradio se réveille à la prochaine mise du contact et que le moteur tourne, si Android l'a "
                    + "gardée en marche jusque-là.",
                    "Ein Start im Hintergrund sendet von sich aus nichts. Die App sendet ihren Befehl, sobald das "
                    + "Radio bei der nächsten Zündung an aufwacht und der Motor läuft, wenn Android die App bis dahin "
                    + "laufen ließ.",
                    "Un avvio in background non invia nulla da solo. L'app invia il suo comando quando l'autoradio si "
                    + "risveglia alla prossima accensione e il motore gira, se Android ha tenuto l'app attiva fino "
                    + "ad allora.",
                    "Um arranque em segundo plano não envia nada por si só. A app envia o seu comando quando o rádio "
                    + "acorda na próxima ignição e o motor trabalha, se o Android tiver mantido a app a correr até lá."},
            {"Check that it works", "Comprova que funciona", "Comprueba que funciona", "Vérifier que cela fonctionne",
                    "Prüfen, ob es funktioniert", "Controlla che funzioni", "Verificar que funciona"},
            {"After a drive where you did not open the app, the log shows \"listener: connected\" and \"watch: service "
                    + "started (by the notification listener)\", then \"power state 5\", \"auto: ignition on, waiting "
                    + "for the engine to run\" and \"auto: engine running\". Without those lines no switch was sent in "
                    + "the background: open the app before you drive.",
                    "Després d'un trajecte sense obrir l'aplicació, el registre mostra «listener: connected» i "
                    + "«watch: service started (by the notification listener)», després «power state 5», «auto: "
                    + "ignition on, waiting for the engine to run» i «auto: engine running». Sense aquestes línies no "
                    + "s'ha enviat cap ordre en segon pla: obre l'aplicació abans de conduir.",
                    "Tras un trayecto sin abrir la aplicación, el registro muestra «listener: connected» y «watch: "
                    + "service started (by the notification listener)», luego «power state 5», «auto: ignition on, "
                    + "waiting for the engine to run» y «auto: engine running». Sin esas líneas no se envió ninguna "
                    + "orden en segundo plano: abre la aplicación antes de conducir.",
                    "Après un trajet sans ouvrir l'application, le journal affiche « listener: connected » et « "
                    + "watch: service started (by the notification listener) », puis « power state 5 », « auto: "
                    + "ignition on, waiting for the engine to run » et « auto: engine running ». Sans ces lignes, "
                    + "aucune commande n'a été envoyée en arrière-plan : ouvrez l'application avant de rouler.",
                    "Nach einer Fahrt, bei der Sie die App nicht geöffnet haben, zeigt das Protokoll „listener: "
                    + "connected“ und „watch: service started (by the notification listener)“, dann „power state "
                    + "5“, „auto: ignition on, waiting for the engine to run“ und „auto: engine running“. Ohne diese "
                    + "Zeilen wurde im Hintergrund kein Befehl gesendet: Öffnen Sie die App vor der Fahrt.",
                    "Dopo un viaggio in cui non hai aperto l'app, il registro mostra «listener: connected» e «watch: "
                    + "service started (by the notification listener)», poi «power state 5», «auto: ignition on, "
                    + "waiting for the engine to run» e «auto: engine running». Senza queste righe non è stato inviato "
                    + "nessun comando in background: apri l'app prima di guidare.",
                    "Depois de uma viagem em que não abriu a app, o registo mostra «listener: connected» e «watch: "
                    + "service started (by the notification listener)», depois «power state 5», «auto: ignition on, "
                    + "waiting for the engine to run» e «auto: engine running». Sem essas linhas não foi enviado "
                    + "nenhum comando em segundo plano: abra a app antes de conduzir."},
            {"\"This head unit does not allow a background start.\"",
                    "«Aquesta ràdio no permet l'inici en segon pla.»",
                    "«Esta radio no permite el inicio en segundo plano.»",
                    "« Cet autoradio ne permet pas le démarrage en arrière-plan. »",
                    "„Dieses Radio erlaubt keinen Start im Hintergrund.“",
                    "«Questa autoradio non consente l'avvio in background.»",
                    "«Este rádio não permite o arranque em segundo plano.»"},
            {"Android 10 and older do not give notification access on low-memory units.",
                    "Android 10 i anteriors no donen accés a les notificacions en unitats amb poca memòria.",
                    "Android 10 y anteriores no dan acceso a notificaciones en unidades con poca memoria.",
                    "Android 10 et versions antérieures ne donnent pas l'accès aux notifications sur les appareils à "
                    + "faible mémoire.",
                    "Android 10 und älter gewähren auf Geräten mit wenig Speicher keinen Benachrichtigungszugriff.",
                    "Android 10 e precedenti non danno l'accesso alle notifiche sui dispositivi con poca memoria.",
                    "O Android 10 e anteriores não dão acesso às notificações em unidades com pouca memória."},
            {"Depends on the head unit", "Depèn de la ràdio", "Depende de la radio", "Dépend de l'autoradio",
                    "Hängt vom Radio ab", "Dipende dall'autoradio", "Depende do rádio"},
            {"Measured on one Android 10 unit. Some head units stop apps themselves and may not let Android start them "
                    + "again. \"This head unit\" below shows its Android version.",
                    "Mesurat en una ràdio amb Android 10. Algunes ràdios aturen les aplicacions pel seu compte i pot "
                    + "ser que no deixin que Android les torni a iniciar. «Aquesta ràdio», més avall, mostra la seva "
                    + "versió d'Android.",
                    "Medido en una radio con Android 10. Algunas radios detienen las aplicaciones por su cuenta y "
                    + "puede que no dejen que Android las vuelva a iniciar. «Esta radio», más abajo, muestra su "
                    + "versión de Android.",
                    "Mesuré sur un autoradio Android 10. Certains autoradios arrêtent eux-mêmes les applications et "
                    + "peuvent empêcher Android de les relancer. « Cet autoradio », plus bas, indique sa version "
                    + "d'Android.",
                    "Gemessen an einem Gerät mit Android 10. Manche Radios beenden Apps selbst und lassen Android sie "
                    + "eventuell nicht neu starten. „Dieses Radio“ weiter unten zeigt seine Android-Version.",
                    "Misurato su un'autoradio con Android 10. Alcune autoradio chiudono le app da sole e potrebbero "
                    + "non lasciare che Android le riavvii. «Questa autoradio», più sotto, mostra la sua versione di "
                    + "Android.",
                    "Medido num rádio com Android 10. Alguns rádios param as apps por si próprios e podem não deixar "
                    + "o Android voltar a iniciá-las. «Este rádio», mais abaixo, mostra a sua versão do Android."},

            // Diagnostics line
            {"Diagnostics line", "Línia de diagnòstics", "Línea de diagnósticos", "Ligne des diagnostics",
                    "Diagnosezeile", "Riga della diagnostica", "Linha de diagnósticos"},
            {"The line at the top of the Log screen, and under Show log in Settings, shows what happens to the log "
                    + "lines while Share diagnostics is on. Lines are stored on the head unit until there is a network, "
                    + "then sent to the developer. A failed send also shows at the bottom of the main screen; tap it to "
                    + "open Settings.",
                    "La línia de dalt de la pantalla Registre, i sota Mostra el registre a Configuració, mostra què "
                    + "passa amb les línies del registre mentre Comparteix diagnòstics està activat. Les línies es "
                    + "guarden a la ràdio fins que hi ha xarxa, i llavors s'envien al desenvolupador. Un enviament "
                    + "fallit també es mostra a baix de la pantalla principal; toca-ho per obrir Configuració.",
                    "La línea de arriba de la pantalla Registro, y bajo Ver registro en Ajustes, muestra qué pasa con "
                    + "las líneas del registro mientras Compartir diagnósticos está activado. Las líneas se guardan en "
                    + "la radio hasta que hay red, y luego se envían al desarrollador. Un envío fallido también se "
                    + "muestra abajo en la pantalla principal; tócalo para abrir Ajustes.",
                    "La ligne en haut de l'écran Journal, et sous Afficher le journal dans Réglages, montre ce que "
                    + "deviennent les lignes du journal tant que Partager les diagnostics est actif. Les lignes sont "
                    + "stockées sur l'autoradio jusqu'à ce qu'il y ait un réseau, puis envoyées au développeur. Un "
                    + "envoi échoué s'affiche aussi en bas de l'écran principal ; touchez-le pour ouvrir Réglages.",
                    "Die Zeile oben auf dem Protokoll-Bildschirm und unter Protokoll anzeigen in den Einstellungen "
                    + "zeigt, was mit den Protokollzeilen geschieht, solange Diagnose teilen an ist. Die Zeilen werden "
                    + "auf dem Radio gespeichert, bis ein Netzwerk da ist, und dann an den Entwickler gesendet. Ein "
                    + "fehlgeschlagenes Senden erscheint auch unten auf dem Hauptbildschirm; tippen Sie darauf, um die "
                    + "Einstellungen zu öffnen.",
                    "La riga in cima alla schermata Registro, e sotto Mostra registro nelle Impostazioni, mostra cosa "
                    + "succede alle righe del registro mentre Condividi diagnostica è attivo. Le righe vengono "
                    + "conservate sull'autoradio finché c'è una rete, poi inviate allo sviluppatore. Un invio non "
                    + "riuscito compare anche in fondo alla schermata principale; toccalo per aprire le Impostazioni.",
                    "A linha no topo do ecrã Registo, e por baixo de Ver registo nas Definições, mostra o que acontece "
                    + "às linhas do registo enquanto Partilhar diagnósticos estiver ligado. As linhas ficam guardadas "
                    + "no rádio até haver rede, e depois são enviadas ao programador. Um envio falhado aparece também "
                    + "no fundo do ecrã principal; toque para abrir as Definições."},
            {"Nothing is stored for sending and nothing is sent.", "No es guarda res per enviar i no s'envia res.",
                    "No se guarda nada para enviar y no se envía nada.",
                    "Rien n'est stocké pour l'envoi et rien n'est envoyé.",
                    "Nichts wird zum Senden gespeichert und nichts gesendet.",
                    "Nulla viene conservato per l'invio e nulla viene inviato.",
                    "Nada é guardado para envio e nada é enviado."},
            {"Nothing was sent since the app started.", "No s'ha enviat res des que s'ha iniciat l'aplicació.",
                    "No se ha enviado nada desde que se inició la aplicación.",
                    "Rien n'a été envoyé depuis le lancement de l'application.",
                    "Seit dem Start der App wurde nichts gesendet.", "Nulla è stato inviato dall'avvio dell'app.",
                    "Nada foi enviado desde que a app arrancou."},
            {"3 lines waiting to send", "3 línies pendents d'enviar", "3 líneas pendientes de enviar",
                    "3 lignes en attente d'envoi", "3 Zeilen warten auf das Senden", "3 righe in attesa di invio",
                    "3 linhas por enviar"},
            {"They go out in the next batch, a few seconds later.", "Surten al proper lot, uns segons després.",
                    "Salen en el próximo lote, unos segundos después.",
                    "Elles partent dans le prochain lot, quelques secondes plus tard.",
                    "Sie gehen im nächsten Paket hinaus, ein paar Sekunden später.",
                    "Partono nel prossimo lotto, qualche secondo dopo.", "Saem no próximo lote, uns segundos depois."},
            {"Sending 3 lines…", "Enviant 3 línies…", "Enviando 3 líneas…", "Envoi de 3 lignes…",
                    "3 Zeilen werden gesendet…", "Invio di 3 righe…", "A enviar 3 linhas…"},
            {"A request is on its way. The dot pulses.", "Hi ha una petició en curs. El punt batega.",
                    "Hay una petición en curso. El punto late.", "Une requête est en cours. Le point clignote.",
                    "Eine Anfrage ist unterwegs. Der Punkt pulsiert.", "Una richiesta è in corso. Il punto pulsa.",
                    "Há um pedido a caminho. O ponto pulsa."},
            {"Sending: 500 of 1240 lines", "Enviant: 500 de 1240 línies", "Enviando: 500 de 1240 líneas",
                    "Envoi : 500 sur 1240 lignes", "Senden: 500 von 1240 Zeilen", "Invio: 500 di 1240 righe",
                    "A enviar: 500 de 1240 linhas"},
            {"A backlog goes out in requests of up to 500 lines. The bar above the line fills as they go.",
                    "Les línies acumulades surten en peticions de fins a 500 línies. La barra sobre la línia s'omple "
                    + "a mesura que surten.",
                    "Las líneas acumuladas salen en peticiones de hasta 500 líneas. La barra sobre la línea se llena "
                    + "a medida que salen.",
                    "Un arriéré part en requêtes de 500 lignes au plus. La barre au-dessus de la ligne se remplit à "
                    + "mesure.",
                    "Ein Rückstau geht in Anfragen von bis zu 500 Zeilen hinaus. Der Balken über der Zeile füllt "
                    + "sich dabei.",
                    "Un arretrato parte in richieste fino a 500 righe. La barra sopra la riga si riempie man mano.",
                    "As linhas acumuladas saem em pedidos de até 500 linhas. A barra acima da linha enche à medida "
                    + "que saem."},
            {"Sent 3 lines at 14:32", "3 línies enviades a les 14:32", "3 líneas enviadas a las 14:32",
                    "3 lignes envoyées à 14:32", "3 Zeilen um 14:32 gesendet", "3 righe inviate alle 14:32",
                    "3 linhas enviadas às 14:32"},
            {"The last batch went out. Then: All sent at 14:32.", "Ha sortit l'últim lot. Després: Tot enviat a les 14:32.",
                    "Salió el último lote. Después: Todo enviado a las 14:32.",
                    "Le dernier lot est parti. Ensuite : Tout envoyé à 14:32.",
                    "Das letzte Paket ist hinaus. Danach: Alles gesendet um 14:32.",
                    "L'ultimo lotto è partito. Poi: Tutto inviato alle 14:32.",
                    "O último lote saiu. Depois: Tudo enviado às 14:32."},
            {"Send failed, 1240 lines from 3 days waiting", "Error d'enviament, 1240 línies de 3 dies pendents",
                    "Error de envío, 1240 líneas de 3 días pendientes",
                    "Échec de l'envoi, 1240 lignes sur 3 jours en attente",
                    "Senden fehlgeschlagen, 1240 Zeilen aus 3 Tagen warten",
                    "Invio non riuscito, 1240 righe di 3 giorni in attesa",
                    "Falha no envio, 1240 linhas de 3 dias pendentes"},
            {"No network, or the upload failed. The lines stay stored and go out at the next try. Up to 30 days or 5 "
                    + "MB are kept; past that the oldest days are dropped.",
                    "Sense xarxa, o la pujada ha fallat. Les línies es queden guardades i surten al proper intent. "
                    + "Es guarden fins a 30 dies o 5 MB; a partir d'aquí es descarten els dies més antics.",
                    "Sin red, o la subida falló. Las líneas se quedan guardadas y salen en el próximo intento. Se "
                    + "guardan hasta 30 días o 5 MB; a partir de ahí se descartan los días más antiguos.",
                    "Pas de réseau, ou l'envoi a échoué. Les lignes restent stockées et partent au prochain essai. "
                    + "Jusqu'à 30 jours ou 5 Mo sont conservés ; au-delà, les jours les plus anciens sont supprimés.",
                    "Kein Netzwerk, oder das Hochladen ist fehlgeschlagen. Die Zeilen bleiben gespeichert und gehen "
                    + "beim nächsten Versuch hinaus. Bis zu 30 Tage oder 5 MB werden behalten; darüber hinaus fallen "
                    + "die ältesten Tage weg.",
                    "Nessuna rete, o il caricamento non è riuscito. Le righe restano conservate e partono al prossimo "
                    + "tentativo. Si conservano fino a 30 giorni o 5 MB; oltre, i giorni più vecchi vengono scartati.",
                    "Sem rede, ou o envio falhou. As linhas ficam guardadas e saem na próxima tentativa. Guardam-se "
                    + "até 30 dias ou 5 MB; além disso os dias mais antigos são descartados."},

            // Troubleshooting
            {"If something is wrong", "Si alguna cosa falla", "Si algo falla", "En cas de problème",
                    "Wenn etwas nicht funktioniert", "Se qualcosa non funziona", "Se algo correr mal"},
            {"\"This app may be harmful\" when installing or updating",
                    "«Aquesta aplicació pot ser perjudicial» en instal·lar o actualitzar",
                    "«Esta aplicación puede ser dañina» al instalar o actualizar",
                    "« Cette application peut être dangereuse » à l'installation ou à la mise à jour",
                    "„Diese App könnte schädlich sein“ beim Installieren oder Aktualisieren",
                    "«Questa app potrebbe essere dannosa» durante l'installazione o l'aggiornamento",
                    "«Esta app pode ser prejudicial» ao instalar ou atualizar"},
            {"Google Play Protect shows this for apps it does not know; this one is not on Google Play. Tap Install "
                    + "anyway. If an update stopped there, tap Install again. To stop the prompt, turn off Scan apps "
                    + "with Play Protect in the Play Store.",
                    "Google Play Protect ho mostra per a aplicacions que no coneix; aquesta no és a Google Play. Toca "
                    + "Instal·la igualment. Si una actualització s'ha aturat aquí, toca Instal·la un altre cop. Per "
                    + "evitar l'avís, desactiva Analitza aplicacions amb Play Protect a Play Store.",
                    "Google Play Protect lo muestra para aplicaciones que no conoce; esta no está en Google Play. Toca "
                    + "Instalar de todos modos. Si una actualización se detuvo ahí, toca Instalar otra vez. Para "
                    + "evitar el aviso, desactiva Analizar aplicaciones con Play Protect en Play Store.",
                    "Google Play Protect l'affiche pour les applications qu'il ne connaît pas ; celle-ci n'est pas sur "
                    + "Google Play. Touchez Installer quand même. Si une mise à jour s'est arrêtée là, touchez de "
                    + "nouveau Installer. Pour ne plus voir l'avertissement, désactivez Analyser les applications "
                    + "avec Play Protect dans le Play Store.",
                    "Google Play Protect zeigt dies bei Apps, die es nicht kennt; diese ist nicht bei Google Play. "
                    + "Tippen Sie auf Trotzdem installieren. Ist ein Update dort stehen geblieben, tippen Sie erneut "
                    + "auf Installieren. Um die Meldung abzustellen, schalten Sie im Play Store Apps mit Play Protect "
                    + "scannen aus.",
                    "Google Play Protect lo mostra per le app che non conosce; questa non è su Google Play. Tocca "
                    + "Installa comunque. Se un aggiornamento si è fermato lì, tocca di nuovo Installa. Per evitare "
                    + "l'avviso, disattiva Scansione app con Play Protect nel Play Store.",
                    "O Google Play Protect mostra isto para apps que não conhece; esta não está no Google Play. "
                    + "Toque em Instalar mesmo assim. Se uma atualização parou aí, toque de novo em Instalar. Para "
                    + "deixar de ver o aviso, desligue Analisar apps com o Play Protect na Play Store."},
            {"The app cannot reach the head unit's car interface. The symbol is dimmed, the switch button is grey and "
                    + "nothing is sent. It only works on Topway head units. If the log shows TWUtil unavailable, try "
                    + "Beta: reach the car without adb, or with adb run adb shell settings put global hidden_api_policy "
                    + "1.",
                    "L'aplicació no pot arribar a la interfície del cotxe de la ràdio. El símbol s'enfosqueix, el botó "
                    + "de commutar és gris i no s'envia res. Només funciona en ràdios Topway. Si el registre mostra "
                    + "TWUtil unavailable, prova Beta: connecta amb el cotxe sense adb, o amb adb executa adb shell "
                    + "settings put global hidden_api_policy 1.",
                    "La aplicación no puede llegar a la interfaz del coche de la radio. El símbolo se atenúa, el botón "
                    + "de cambiar está gris y no se envía nada. Solo funciona en radios Topway. Si el registro muestra "
                    + "TWUtil unavailable, prueba Beta: conectar con el coche sin adb, o con adb ejecuta adb shell "
                    + "settings put global hidden_api_policy 1.",
                    "L'application ne peut pas joindre l'interface véhicule de l'autoradio. Le symbole est atténué, le "
                    + "bouton de bascule est gris et rien n'est envoyé. Elle ne fonctionne que sur les autoradios "
                    + "Topway. Si le journal affiche TWUtil unavailable, essayez Bêta : joindre le véhicule sans adb, "
                    + "ou avec adb lancez adb shell settings put global hidden_api_policy 1.",
                    "Die App erreicht die Fahrzeugschnittstelle des Radios nicht. Das Symbol ist abgedunkelt, die "
                    + "Umschalttaste grau und es wird nichts gesendet. Sie funktioniert nur auf Topway-Radios. Zeigt "
                    + "das Protokoll TWUtil unavailable, versuchen Sie Beta: Auto ohne adb erreichen, oder führen Sie "
                    + "mit adb adb shell settings put global hidden_api_policy 1 aus.",
                    "L'app non riesce a raggiungere l'interfaccia auto dell'autoradio. Il simbolo è attenuato, il "
                    + "pulsante di commutazione è grigio e non viene inviato nulla. Funziona solo su autoradio Topway. "
                    + "Se il registro mostra TWUtil unavailable, prova Beta: raggiungi l'auto senza adb, oppure con "
                    + "adb esegui adb shell settings put global hidden_api_policy 1.",
                    "A app não consegue chegar à interface do carro do rádio. O símbolo fica esbatido, o botão de "
                    + "alternar fica cinzento e nada é enviado. Só funciona em rádios Topway. Se o registo mostrar "
                    + "TWUtil unavailable, experimente Beta: ligar ao carro sem adb, ou com adb execute adb shell "
                    + "settings put global hidden_api_policy 1."},
            {"\"No answer from the car.\"", "«El cotxe no respon.»", "«El coche no responde.»",
                    "« Le véhicule ne répond pas. »", "„Keine Antwort vom Auto.“", "«Nessuna risposta dall'auto.»",
                    "«O carro não responde.»"},
            {"The switch was sent but not confirmed within 3 seconds. Check the instrument cluster before you tap "
                    + "again: it may have worked. With \"Nothing sent.\" after it, the car gave no status in time and "
                    + "no switch went out.",
                    "L'ordre s'ha enviat però no s'ha confirmat en 3 segons. Comprova el quadre d'instruments abans "
                    + "de tornar a tocar: potser ha funcionat. Amb «No s'ha enviat res.» al darrere, el cotxe no ha "
                    + "donat l'estat a temps i no ha sortit cap ordre.",
                    "La orden se envió pero no se confirmó en 3 segundos. Comprueba el cuadro de instrumentos antes "
                    + "de volver a tocar: puede que haya funcionado. Con «No se ha enviado nada.» detrás, el coche no "
                    + "dio su estado a tiempo y no salió ninguna orden.",
                    "La commande a été envoyée mais pas confirmée dans les 3 secondes. Vérifiez le tableau de bord "
                    + "avant de toucher à nouveau : elle a peut-être fonctionné. Suivi de « Rien n'a été envoyé. », "
                    + "le véhicule n'a pas donné son état à temps et aucune commande n'est partie.",
                    "Der Befehl wurde gesendet, aber nicht innerhalb von 3 Sekunden bestätigt. Prüfen Sie das "
                    + "Kombiinstrument, bevor Sie erneut tippen: Es hat vielleicht funktioniert. Mit „Nichts "
                    + "gesendet.“ dahinter hat das Auto nicht rechtzeitig seinen Status gemeldet und es ging kein "
                    + "Befehl hinaus.",
                    "Il comando è stato inviato ma non confermato entro 3 secondi. Controlla il quadro strumenti prima "
                    + "di toccare di nuovo: potrebbe aver funzionato. Con «Nulla inviato.» dopo, l'auto non ha dato "
                    + "il suo stato in tempo e non è partito nessun comando.",
                    "O comando foi enviado mas não confirmado em 3 segundos. Verifique o painel de instrumentos antes "
                    + "de tocar de novo: pode ter funcionado. Com «Nada enviado.» a seguir, o carro não deu o estado a "
                    + "tempo e não saiu nenhum comando."},
            {"Nothing happens at engine start", "No passa res en arrencar el motor", "No pasa nada al arrancar el motor",
                    "Rien ne se passe au démarrage du moteur", "Beim Motorstart passiert nichts",
                    "Non succede nulla all'avvio del motore", "Nada acontece ao arrancar o motor"},
            {"Check that Switch off at engine start is on, and that the app was running: open it once and leave it on "
                    + "screen when you switch the ignition off, or turn Background start on. The log shows \"wake\" "
                    + "and \"auto:\" lines when the app saw the engine start.",
                    "Comprova que Desactiva en arrencar el motor està activat, i que l'aplicació estava en marxa: "
                    + "obre-la un cop i deixa-la a la pantalla quan treguis el contacte, o activa Inici en segon pla. "
                    + "El registre mostra línies «wake» i «auto:» quan l'aplicació ha vist l'arrencada.",
                    "Comprueba que Desactivar al arrancar el motor está activado, y que la aplicación estaba en "
                    + "marcha: ábrela una vez y déjala en pantalla al quitar el contacto, o activa Inicio en segundo "
                    + "plano. El registro muestra líneas «wake» y «auto:» cuando la aplicación vio el arranque.",
                    "Vérifiez que Désactiver au démarrage du moteur est actif, et que l'application était lancée : "
                    + "ouvrez-la une fois et laissez-la à l'écran en coupant le contact, ou activez Démarrage en "
                    + "arrière-plan. Le journal affiche des lignes « wake » et « auto: » quand l'application a vu le "
                    + "démarrage.",
                    "Prüfen Sie, ob Beim Motorstart ausschalten an ist und ob die App lief: Öffnen Sie sie einmal und "
                    + "lassen Sie sie auf dem Bildschirm, wenn Sie die Zündung ausschalten, oder schalten Sie Start im "
                    + "Hintergrund ein. Das Protokoll zeigt „wake“- und „auto:“-Zeilen, wenn die App den Motorstart "
                    + "gesehen hat.",
                    "Controlla che Disattiva all'avvio del motore sia attivo, e che l'app fosse in esecuzione: aprila "
                    + "una volta e lasciala sullo schermo quando spegni il quadro, o attiva Avvio in background. Il "
                    + "registro mostra righe «wake» e «auto:» quando l'app ha visto l'avvio del motore.",
                    "Verifique que Desligar ao arrancar o motor está ligado, e que a app estava a correr: abra-a uma "
                    + "vez e deixe-a no ecrã quando desligar a ignição, ou ligue Arranque em segundo plano. O registo "
                    + "mostra linhas «wake» e «auto:» quando a app viu o arranque do motor."},
            {"Stop-start is on though the screen says OFF", "L'Stop & Start està activat però la pantalla diu INACTIU",
                    "El Stop & Start está activado aunque la pantalla dice INACTIVO",
                    "Le Stop & Start est actif alors que l'écran indique INACTIF",
                    "Stop & Start ist an, obwohl der Bildschirm AUS zeigt",
                    "Lo Stop & Start è attivo anche se lo schermo dice DISATTIVO",
                    "O Stop & Start está ligado mas o ecrã diz DESLIGADO"},
            {"Tap Car shows the other state, then Switch stop-start once.",
                    "Toca El cotxe mostra l'altre estat i després Commuta Stop & Start un cop.",
                    "Toca El coche muestra el otro estado y luego Cambiar Stop & Start una vez.",
                    "Touchez Le véhicule affiche l'autre état, puis Basculer Stop & Start une fois.",
                    "Tippen Sie auf Auto zeigt den anderen Zustand, dann einmal auf Stop & Start umschalten.",
                    "Tocca L'auto mostra l'altro stato, poi Commuta Stop & Start una volta.",
                    "Toque em O carro mostra o outro estado e depois em Alternar Stop & Start uma vez."},
    };
}
