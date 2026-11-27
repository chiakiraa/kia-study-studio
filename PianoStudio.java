import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.nio.file.*;
import java.time.*;
import java.util.*;
import java.util.List;

public class PianoStudio {
    static final Color BG=new Color(250,246,250), INK=new Color(60,43,64), MUTED=new Color(128,110,132), PINK=new Color(191,91,137), PALE=new Color(246,227,237);
    static final Font BODY=new Font("Segoe UI",Font.PLAIN,14);
    static class Day {
        String date,title,context,goal; String[][] sessions;
        Day(String d,String t,String c,String g,String[][] s){date=d;title=t;context=c;goal=g;sessions=s;}
    }
    static final Day[] DAYS={
        new Day("2026-11-27","Venerdi 27 novembre","Lezione fino alle 17:30 · Rientro verso le 18:30","Capire Strategy e Template Method e spiegare la loro differenza.",new String[][]{
            {"19:30 - 20:15","Strategy","Problema concreto, ruoli, UML e un esempio di codice."},
            {"20:25 - 21:10","Template Method","Passi dell'algoritmo, hook e confronto con Strategy."}}),
        new Day("2026-11-28","Sabato 28 novembre","Circa 4 ore e mezza effettive · Pause comprese negli intervalli","Distinguere State da Strategy e Observer da Mediator.",new String[][]{
            {"10:00 - 10:25","Richiamo senza appunti","Spiega Strategy e Template Method e ricostruisci i ruoli."},
            {"10:25 - 11:35","State","Stati, transizioni, codice e confronto con Strategy."},
            {"11:50 - 12:50","Observer","Iscrizione, notifica, push/pull e flusso delle chiamate."},
            {"15:00 - 16:00","Mediator","Coordinamento delle interazioni e confronto con Observer."},
            {"16:20 - 17:00","Quiz misto","Teoria e riconoscimento di UML e codice; annota gli errori."}}),
        new Day("2026-11-29","Domenica 29 novembre","Circa 5 ore effettive · Mattina e pomeriggio","Capire quattro nuovi pattern e iniziare Visitor.",new String[][]{
            {"10:00 - 10:25","Ripasso attivo","Richiama scopo e ruoli dei pattern precedenti."},
            {"10:25 - 11:25","Command","Command, Invoker e Receiver; esecuzione e annullamento."},
            {"11:40 - 12:30","Chain of Responsibility","Passaggio della richiesta, gestori e fine della catena."},
            {"14:30 - 15:15","Iterator","Attraversamento della collezione senza esporne la struttura."},
            {"15:30 - 16:20","Memento","Originator, Memento, Caretaker e incapsulamento."},
            {"16:40 - 17:25","Visitor: primo approccio","Problema, esempio concreto e ruoli; approfondimento lunedi."},
            {"17:25 - 17:45","Richiamo e dubbi","Spiega i nuovi pattern e annota cosa riprendere."}}),
        new Day("2026-11-30","Lunedi 30 novembre","Lezione dalle 14:30 · Partenza entro le 13:30, con margine per il pranzo","Aver affrontato tutti gli 11 pattern.",new String[][]{
            {"09:00 - 09:20","Richiamo di domenica","Command, Chain of Responsibility, Iterator e Memento."},
            {"09:20 - 10:35","Visitor","accept, visit, doppio dispatch e flusso delle chiamate."},
            {"10:50 - 12:00","Interpreter","Grammatica, espressioni terminali/non terminali e ricorsione."},
            {"12:00 - 12:20","Verifica senza appunti","Ricostruisci Visitor e Interpreter con un esempio."}}),
        new Day("2026-12-01","Martedi 1 dicembre","Lezione fino alle 12:30 circa · Rientro verso le 13:30, poi pranzo e pausa","Riconoscere i pattern e correggere le ultime lacune.",new String[][]{
            {"15:00 - 15:45","Richiamo completo","Tutti i pattern: scopo, ruoli, struttura e limiti."},
            {"16:00 - 16:45","Confronti e teoria","State/Strategy, Strategy/Template Method, Observer/Mediator."},
            {"17:00 - 17:50","Simulazione mista","Teoria, UML e codice, senza consultare gli appunti."},
            {"18:05 - 18:50","Correzione ragionata","Riprendi solo gli errori e i punti ancora incerti."}}),
        new Day("2026-12-02","Mercoledi 2 dicembre","Lavoro al mattino · Esonero al pomeriggio · Considera il viaggio","Arrivare alla prova con energie e concetti chiari.",new String[][]{
            {"Solo se hai tempo","Richiamo leggero facoltativo","15-20 minuti: ruoli, confronti ed errori frequenti. Nessun argomento nuovo."}})
    };
    static final String[] PATTERNS={"Strategy","Template Method","State","Observer","Mediator","Command","Chain of Responsibility","Iterator","Memento","Visitor","Interpreter"};
    final Properties state=new Properties();
    final Path save=Paths.get(System.getProperty("user.home"),"PianoStudioEsonero5","progressi.properties");
    JPanel root,content,daysPanel; JLabel overallText,timerText,status; JProgressBar overall; JButton[] dayButtons; int selected=0,seconds=25*60; javax.swing.Timer timer; boolean loading=false;
    PianoStudio(boolean read){if(read && Files.exists(save))try(InputStream in=Files.newInputStream(save)){state.load(in);}catch(IOException e){SwingUtilities.invokeLater(()->JOptionPane.showMessageDialog(null,"Impossibile leggere i progressi salvati: "+e.getMessage()));}}
    static JLabel label(String s,int size,boolean bold,Color c){JLabel l=new JLabel(s);l.setFont(BODY.deriveFont(bold?Font.BOLD:Font.PLAIN,(float)size));l.setForeground(c);return l;}
    static JPanel vertical(){JPanel p=new JPanel();p.setOpaque(false);p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));return p;}
    static JTextArea text(String s,int size){JTextArea a=new JTextArea(s);a.setFont(BODY.deriveFont((float)size));a.setForeground(MUTED);a.setOpaque(false);a.setEditable(false);a.setLineWrap(true);a.setWrapStyleWord(true);a.setFocusable(false);a.setBorder(null);return a;}
    static JButton button(String s){JButton b=new JButton(s);b.setFont(BODY);b.setForeground(INK);b.setBackground(PALE);b.setFocusPainted(false);b.setBorder(new EmptyBorder(10,14,10,14));b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));return b;}
    JPanel build(){
        root=new JPanel(new BorderLayout(22,0));root.setBackground(BG);root.setBorder(new EmptyBorder(24,24,24,24));
        JPanel side=vertical();side.setPreferredSize(new Dimension(245,650));
        side.add(label("KIA / STUDY PLANNER",12,true,PINK));side.add(Box.createVerticalStrut(12));side.add(label("Un passo alla volta.",23,true,INK));side.add(Box.createVerticalStrut(8));side.add(label("Esonero 5 · 2 dicembre 2026",14,false,MUTED));side.add(Box.createVerticalStrut(24));
        overallText=label("",14,true,INK);side.add(overallText);side.add(Box.createVerticalStrut(8));overall=new JProgressBar(0,100);overall.setForeground(PINK);overall.setBackground(PALE);overall.setBorderPainted(false);overall.setMaximumSize(new Dimension(245,9));side.add(overall);side.add(Box.createVerticalStrut(24));
        daysPanel=vertical();dayButtons=new JButton[DAYS.length];for(int i=0;i<DAYS.length;i++){final int n=i;JButton b=button(DAYS[i].title);b.setHorizontalAlignment(SwingConstants.LEFT);b.setMaximumSize(new Dimension(245,44));b.addActionListener(e->{selected=n;showDay();});dayButtons[i]=b;daysPanel.add(b);daysPanel.add(Box.createVerticalStrut(7));}side.add(daysPanel);side.add(Box.createVerticalStrut(20));
        side.add(label("FOCUS TIMER",11,true,PINK));side.add(Box.createVerticalStrut(4));timerText=label("25:00",34,true,INK);side.add(timerText);
        JPanel controls=new JPanel(new FlowLayout(FlowLayout.LEFT,0,6));controls.setOpaque(false);JButton start=button("Avvia / Pausa"),reset=button("Reset");controls.add(start);controls.add(reset);side.add(controls);
        timer=new javax.swing.Timer(1000,e->{if(seconds>0)seconds--;timerText.setText(String.format("%02d:%02d",seconds/60,seconds%60));if(seconds==0){timer.stop();Toolkit.getDefaultToolkit().beep();JOptionPane.showMessageDialog(root,"Blocco completato. Concediti una pausa di 5 minuti!","Pausa meritata",JOptionPane.INFORMATION_MESSAGE);}});
        start.addActionListener(e->{if(timer.isRunning())timer.stop();else if(seconds>0)timer.start();});reset.addActionListener(e->{timer.stop();seconds=1500;timerText.setText("25:00");});
        side.add(Box.createVerticalStrut(8));side.add(text("Orari proposti, modificabili nella pratica. I viaggi non sono ore di studio.",12));
        status=label("Salvataggio automatico attivo",11,false,MUTED);side.add(Box.createVerticalStrut(12));side.add(status);root.add(side,BorderLayout.WEST);
        content=vertical();JScrollPane scroll=new JScrollPane(content);scroll.setBorder(null);scroll.getViewport().setBackground(BG);scroll.getVerticalScrollBar().setUnitIncrement(18);root.add(scroll,BorderLayout.CENTER);
        LocalDate today=LocalDate.now();for(int i=0;i<DAYS.length;i++)if(DAYS[i].date.equals(today.toString()))selected=i;
        showDay();return root;
    }
    void persist(){try{Files.createDirectories(save.getParent());Path tmp=save.resolveSibling("progressi.tmp");try(OutputStream out=Files.newOutputStream(tmp)){state.store(out,"Piano studio - progressi e note");}Files.move(tmp,save,StandardCopyOption.REPLACE_EXISTING);status.setText("Progressi salvati");}catch(IOException e){status.setText("Salvataggio non riuscito");status.setToolTipText(e.getMessage());}}
    String key(int d,int s){return "session."+d+"."+s;}
    int done(int d){int n=0;for(int i=0;i<DAYS[d].sessions.length;i++)if(Boolean.parseBoolean(state.getProperty(key(d,i))))n++;return n;}
    void refresh(){int total=0,n=0;for(int i=0;i<DAYS.length-1;i++){total+=DAYS[i].sessions.length;n+=done(i);}overall.setValue(n*100/total);overallText.setText(n+" / "+total+" sessioni completate");for(int i=0;i<dayButtons.length;i++){dayButtons[i].setBackground(i==selected?PINK:PALE);dayButtons[i].setForeground(i==selected?Color.WHITE:INK);dayButtons[i].setToolTipText(done(i)+" / "+DAYS[i].sessions.length+" completate");}}
    JPanel card(){JPanel p=vertical();p.setOpaque(true);p.setBackground(Color.WHITE);p.setBorder(new CompoundBorder(new LineBorder(new Color(235,221,233),1,true),new EmptyBorder(16,18,16,18)));p.setAlignmentX(Component.LEFT_ALIGNMENT);return p;}
    void addCard(JPanel p){content.add(p);content.add(Box.createVerticalStrut(12));}
    void showDay(){
        loading=true;content.removeAll();Day d=DAYS[selected];JLabel kicker=label("IL TUO PIANO / "+(selected+1)+" DI 6",12,true,PINK);kicker.setAlignmentX(0);content.add(kicker);content.add(Box.createVerticalStrut(10));content.add(label(d.title,29,true,INK));content.add(Box.createVerticalStrut(8));JTextArea ctx=text(d.context,14);ctx.setAlignmentX(0);content.add(ctx);content.add(Box.createVerticalStrut(18));
        JPanel goal=card();goal.setBackground(PALE);goal.add(label("TRAGUARDO DEL GIORNO",11,true,PINK));goal.add(Box.createVerticalStrut(7));goal.add(text(d.goal,16));addCard(goal);
        for(int i=0;i<d.sessions.length;i++){final String k=key(selected,i);String[] s=d.sessions[i];JPanel c=card();c.add(label(s[0],12,true,PINK));c.add(Box.createVerticalStrut(7));JCheckBox check=new JCheckBox(s[1],Boolean.parseBoolean(state.getProperty(k)));check.setOpaque(false);check.setFont(BODY.deriveFont(Font.BOLD,18f));check.setForeground(INK);check.setFocusPainted(false);check.setAlignmentX(0);c.add(check);c.add(Box.createVerticalStrut(5));c.add(text(s[2],14));check.addActionListener(e->{state.setProperty(k,""+check.isSelected());persist();refresh();});addCard(c);}
        JPanel method=card();method.add(label("IL METODO PER OGNI PATTERN",11,true,PINK));method.add(Box.createVerticalStrut(8));method.add(text("Problema concreto > slide > UML e codice > spiegazione senza appunti. Studia anche applicabilita, conseguenze e confronti. Se resti indietro, riduci la riscrittura e proteggi il ripasso di martedi.",14));addCard(method);
        JPanel mastery=card();mastery.add(label("COME TI SENTI SUI PATTERN?",11,true,PINK));mastery.add(Box.createVerticalStrut(8));
        JPanel grid=new JPanel(new GridLayout(0,2,8,6));grid.setOpaque(false);for(String pattern:PATTERNS){grid.add(label(pattern,13,false,INK));JComboBox<String> box=new JComboBox<>(new String[]{"Da studiare","Da riprendere","Quasi","Pronto"});box.setFont(BODY.deriveFont(12f));int value;try{value=Integer.parseInt(state.getProperty("mastery."+pattern,"0"));}catch(NumberFormatException e){value=0;}box.setSelectedIndex(Math.max(0,Math.min(3,value)));box.addActionListener(e->{state.setProperty("mastery."+pattern,""+box.getSelectedIndex());persist();});grid.add(box);}mastery.add(grid);addCard(mastery);
        JPanel notes=card();notes.add(label("DUBBI ED ERRORI DA RIPRENDERE",11,true,PINK));notes.add(Box.createVerticalStrut(8));JTextArea note=new JTextArea(state.getProperty("notes."+selected,""),4,30);note.setFont(BODY);note.setForeground(INK);note.setLineWrap(true);note.setWrapStyleWord(true);final int day=selected;note.getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){public void insertUpdate(javax.swing.event.DocumentEvent e){saveNote();}public void removeUpdate(javax.swing.event.DocumentEvent e){saveNote();}public void changedUpdate(javax.swing.event.DocumentEvent e){saveNote();}void saveNote(){if(!loading){state.setProperty("notes."+day,note.getText());persist();}}});notes.add(new JScrollPane(note));addCard(notes);
        JTextArea disclaimer=text("Programma provvisorio sugli 11 pattern comportamentali GoF: contenuto del PDF non ancora verificato. Il richiamo di mercoledi e facoltativo ed escluso dall'avanzamento generale.",12);disclaimer.setAlignmentX(0);content.add(disclaimer);refresh();loading=false;content.revalidate();content.repaint();SwingUtilities.invokeLater(()->{Container p=content.getParent().getParent();if(p instanceof JScrollPane)((JScrollPane)p).getVerticalScrollBar().setValue(0);});
    }
    public static void main(String[] args)throws Exception{
        UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());UIManager.put("Label.font",BODY);UIManager.put("Button.font",BODY);UIManager.put("CheckBox.font",BODY);
        if(args.length>0 && args[0].equals("--self-test")){if(DAYS.length!=6||PATTERNS.length!=11)throw new AssertionError();int total=0;for(int i=0;i<5;i++)total+=DAYS[i].sessions.length;if(total!=22)throw new AssertionError("sessions="+total);SwingUtilities.invokeAndWait(()->{PianoStudio a=new PianoStudio(false);a.build();a.state.setProperty(a.key(0,0),"true");if(a.done(0)!=1)throw new AssertionError();for(int i=0;i<6;i++){a.selected=i;a.showDay();}if(a.overall.getValue()!=4)throw new AssertionError();a.timer.stop();});System.out.println("OK: 6 giorni, 11 pattern, 22 sessioni + richiamo facoltativo; navigazione e progressi verificati.");return;}
        SwingUtilities.invokeLater(()->{PianoStudio app=new PianoStudio(true);JFrame f=new JFrame("Kia Study Planner | Esonero 5");f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);f.setContentPane(app.build());f.setSize(1120,850);f.setMinimumSize(new Dimension(900,620));f.setLocationRelativeTo(null);f.setVisible(true);});
    }
}
