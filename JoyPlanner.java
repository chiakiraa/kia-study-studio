import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.*;
import java.time.LocalDate;
import java.util.*;

/** Gentle rewards: one-time milestones, no penalties and no artificial streaks. */
public class JoyPlanner extends ModernPlanner {
    static final String[][] BADGES={
        {"first","Il primo passo","Completa la prima sessione.","01"},
        {"five","Stai prendendo il ritmo","Completa 5 sessioni del piano.","05"},
        {"half","A meta del viaggio","Completa 11 delle 22 sessioni.","11"},
        {"all","Percorso completato","Completa tutte le 22 sessioni obbligatorie.","22"},
        {"day","Una giornata tutta tua","Completa tutte le sessioni di un giorno, da venerdi a martedi.","DAY"},
        {"ready","Questo lo so!","Segna almeno un pattern come Pronto.","A+"},
        {"expert","Undici piccole conquiste","Segna tutti gli 11 pattern come Pronto.","GOF"},
        {"focus","Nel mio mondo","Porta a termine un timer focus di 25 minuti.","25"},
        {"focus4","Spazio alla concentrazione","Porta a termine 4 timer focus.","100"},
        {"notes","I dubbi sono un inizio","Scrivi una nota di almeno 20 caratteri.","?"}
    };
    JLabel motivation; Celebration celebration; boolean focusCounted=false;String lastCelebration="";
    JoyPlanner(boolean read){super(read);}
    int focusCount(){try{return Integer.parseInt(state.getProperty("focus.completed","0"));}catch(Exception e){return 0;}}
    int readyCount(){int n=0;for(String p:PATTERNS)if("3".equals(state.getProperty("mastery."+p)))n++;return n;}
    boolean eligible(String id){int n=totalDone();if(id.equals("first"))return n>=1;if(id.equals("five"))return n>=5;if(id.equals("half"))return n>=11;if(id.equals("all"))return n==22;
        if(id.equals("day")){for(int i=0;i<5;i++)if(done(i)==DAYS[i].sessions.length)return true;return false;}
        if(id.equals("ready"))return readyCount()>=1;if(id.equals("expert"))return readyCount()==11;if(id.equals("focus"))return focusCount()>=1;if(id.equals("focus4"))return focusCount()>=4;
        if(id.equals("notes")){for(int i=0;i<6;i++)if(state.getProperty("notes."+i,"").trim().length()>=20)return true;}return false;}
    java.util.List<String> unlock(){java.util.List<String> added=new ArrayList<>();for(String[] badge:BADGES)if(eligible(badge[0])&&!state.containsKey("achievement."+badge[0])){state.setProperty("achievement."+badge[0],LocalDate.now().toString());added.add(badge[1]);}return added;}
    int unlockedCount(){int n=0;for(String[] b:BADGES)if(state.containsKey("achievement."+b[0]))n++;return n;}
    String message(){int n=totalDone();if(n==0)return "Basta il primo piccolo passo. Scegli una sessione e comincia.";if(n<5)return "Hai iniziato, Kia. "+n+" piccoli passi sono gia tuoi.";if(n<11)return "Stai costruendo le basi. Una sessione alla volta.";if(n<22)return "Oltre meta percorso! Riprendi dal prossimo passo, con calma.";return "Il percorso e completo. Adesso fidati anche del lavoro fatto.";}
    void onFocusComplete(){state.setProperty("focus.completed",""+(focusCount()+1));java.util.List<String> badges=unlock();if(!testing)super.persist();celebrate(badges.isEmpty()?"25 minuti dedicati a te. Pausa meritata!":"Achievement: "+String.join(" + ",badges));showDay();}
    void persist(){java.util.List<String> added=unlock();super.persist();if(!added.isEmpty())celebrate("Achievement: "+String.join(" + ",added));}
    void refresh(){super.refresh();if(motivation!=null)motivation.setText(message());}
    void celebrate(String s){lastCelebration=s;if(celebration!=null&&!testing&&!running)celebration.start(s);}
    void showDay(){super.showDay();if(body==null)return;SoftButton achievements=new SoftButton("Traguardi  "+unlockedCount()+"/10");achievements.active=view==3;achievements.setBorder(new javax.swing.border.EmptyBorder(11,11,11,11));achievements.addActionListener(e->{view=3;showDay();});nav.add(achievements);
        if(view==3){body.removeAll();RoundPanel heading=new RoundPanel(new Color(190,83,134),new BorderLayout());heading.end=PURPLE;JPanel h=stack();h.add(txt("LE TUE PICCOLE VITTORIE",11,true,Color.WHITE));space(h,10);h.add(txt(unlockedCount()+" / 10 achievement",27,true,Color.WHITE));space(h,8);h.add(wrap("Ogni conquista resta tua. Nessuna penalita se fai una pausa o correggi una spunta.",13,Color.WHITE));heading.add(h);cap(heading,160);addBlock(heading);
            for(String[] b:BADGES){boolean won=state.containsKey("achievement."+b[0]);RoundPanel c=new RoundPanel(won?new Color(251,238,247):Color.WHITE,new BorderLayout(15,5));c.setBorder(new javax.swing.border.EmptyBorder(17,18,17,18));Medal medal=new Medal(b[3],won);c.add(medal,BorderLayout.WEST);JPanel words=stack();words.add(txt(b[1],17,true,won?ROSE:DARK));space(words,5);words.add(wrap(b[2],12,SUB));space(words,5);words.add(txt(won?"SBLOCCATO · "+state.getProperty("achievement."+b[0]):"DA SBLOCCARE",10,true,won?PURPLE:SUB));c.add(words);cap(c,126);addBlock(c);}
        }else{RoundPanel banner=new RoundPanel(new Color(242,232,248),new BorderLayout());banner.setBorder(new javax.swing.border.EmptyBorder(12,16,12,16));JTextArea line=wrap(message(),13,PURPLE);banner.add(line);cap(banner,65);body.add(banner,Math.min(2,body.getComponentCount()));}
        body.revalidate();body.repaint();nav.revalidate();nav.repaint();}
    JComponent session(int day,int index){JComponent c=super.session(day,index);SoftButton check=findButton(c);if(check!=null){for(ActionListener a:check.getActionListeners())check.removeActionListener(a);check.addActionListener(e->{boolean was=Boolean.parseBoolean(state.getProperty(key(day,index)));state.setProperty(key(day,index),String.valueOf(!was));java.util.List<String> badges=unlock();super.persist();showDay();if(!was)celebrate(badges.isEmpty()?"Una sessione in piu. Brava, Kia!":"Achievement: "+String.join(" + ",badges));});}return c;}
    static SoftButton findButton(Container c){for(Component x:c.getComponents()){if(x instanceof SoftButton)return (SoftButton)x;if(x instanceof Container){SoftButton b=findButton((Container)x);if(b!=null)return b;}}return null;}
    static class Medal extends JComponent{String symbol;boolean won;Medal(String s,boolean w){symbol=s;won=w;setPreferredSize(new Dimension(58,68));}
        protected void paintComponent(Graphics gg){Graphics2D g=(Graphics2D)gg.create();quality(g);g.setColor(won?new Color(218,158,193):new Color(224,218,234));g.fillPolygon(new int[]{15,28,24,10},new int[]{40,40,66,58},4);g.fillPolygon(new int[]{30,43,48,34},new int[]{40,40,58,66},4);g.setPaint(new GradientPaint(0,0,won?new Color(240,199,135):new Color(237,231,242),55,55,won?new Color(227,154,191):new Color(216,207,229)));g.fillOval(3,0,52,52);g.setColor(won?new Color(148,79,117):SUB);g.setStroke(new BasicStroke(1.4f));g.drawOval(8,5,42,42);g.setFont(BODY.deriveFont(Font.BOLD,14f));FontMetrics fm=g.getFontMetrics();g.drawString(symbol,(58-fm.stringWidth(symbol))/2,31);g.dispose();}}
    static class Celebration extends JComponent {
        javax.swing.Timer motion;long began;String title="";float t;float[][] particles=new float[52][5];
        Celebration(){setOpaque(false);}public boolean contains(int x,int y){return false;}
        void start(String s){title=s;began=System.nanoTime();Random r=new Random();for(float[] p:particles){p[0]=r.nextFloat();p[1]=r.nextFloat();p[2]=r.nextFloat()*5+2;p[3]=r.nextFloat()*6.28f;p[4]=r.nextFloat();}if(motion!=null)motion.stop();setVisible(true);motion=new javax.swing.Timer(16,e->{t=(System.nanoTime()-began)/1000000000f;if(t>3.5f){motion.stop();setVisible(false);}repaint();});motion.start();}
        protected void paintComponent(Graphics gg){Graphics2D g=(Graphics2D)gg.create();quality(g);float fade=Math.min(1,Math.min(t*5,(3.5f-t)*2));g.setComposite(AlphaComposite.SrcOver.derive(Math.max(0,fade)));for(float[] p:particles){float x=p[0]*getWidth()+(float)Math.sin(t*2+p[3])*32,y=-40+p[1]*90+t*(90+p[2]*20);g.setColor(p[4]>.66?new Color(231,182,103):p[4]>.33?ROSE:PURPLE);AffineTransform old=g.getTransform();g.translate(x,y);g.rotate(t+p[3]);g.fillRoundRect(0,0,6,11,3,3);g.setTransform(old);}int w=Math.min(660,getWidth()-70),x=(getWidth()-w)/2,y=28;g.setColor(new Color(64,37,77,225));g.fillRoundRect(x,y,w,78,24,24);g.setFont(BODY.deriveFont(Font.BOLD,16f));g.setColor(Color.WHITE);String titleLine=title;FontMetrics fm=g.getFontMetrics();while(fm.stringWidth(titleLine)>w-36&&titleLine.length()>4)titleLine=titleLine.substring(0,titleLine.length()-4)+"...";g.drawString(titleLine,x+(w-fm.stringWidth(titleLine))/2,y+33);g.setFont(BODY.deriveFont(12f));String sub="Un piccolo passo conta. Anche questo.";fm=g.getFontMetrics();g.drawString(sub,x+(w-fm.stringWidth(sub))/2,y+55);g.dispose();}
    }
    void testRewards()throws Exception{if(unlockedCount()!=0)throw new AssertionError("new state");state.setProperty(key(0,0),"true");if(unlock().size()!=1)throw new AssertionError("first");if(!unlock().isEmpty())throw new AssertionError("duplicate");state.setProperty(key(0,0),"false");if(unlockedCount()!=1)throw new AssertionError("lost badge");for(int d=0;d<5;d++)for(int s=0;s<DAYS[d].sessions.length;s++)state.setProperty(key(d,s),"true");for(String p:PATTERNS)state.setProperty("mastery."+p,"3");state.setProperty("focus.completed","4");state.setProperty("notes.0","Un dubbio importante da riprendere insieme.");unlock();if(unlockedCount()!=10)throw new AssertionError("all rewards");PropertiesRoundTrip.check(state);state.clear();remaining=1;deadline=System.currentTimeMillis()-100;running=true;for(ActionListener listener:timer.getActionListeners())listener.actionPerformed(new ActionEvent(timer,0,"test"));if(focusCount()!=1||!state.containsKey("achievement.focus"))throw new AssertionError("timer completion callback");state.clear();}
    public static void main(String[] args)throws Exception{UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());SwingUtilities.invokeAndWait(()->{try{JoyPlanner a=new JoyPlanner(args.length==0);a.testing=args.length>0;a.build();if(args.length>0){if(args[0].equals("--self-test")){a.testRewards();for(int d=0;d<6;d++)for(int v=0;v<4;v++){a.selected=d;a.view=v;a.showDay();a.root.setSize(1280,900);layoutTree(a.root);}System.out.println("OK: 24 viste; 10 achievement, soglie, unicita, permanenza e salvataggio verificati.");a.timer.stop();return;}if(args[0].equals("--preview")){a.state.setProperty(a.key(0,0),"true");a.unlock();a.selected=0;a.view=3;a.showDay();a.root.setSize(1280,900);layoutTree(a.root);BufferedImage img=new BufferedImage(1280,900,BufferedImage.TYPE_INT_RGB);Graphics2D g=img.createGraphics();a.root.printAll(g);g.dispose();ImageIO.write(img,"png",new File(args[1]));a.timer.stop();return;}}
            if(!a.unlock().isEmpty())a.persist();JFrame f=new JFrame("Kia Study Studio | Piccole conquiste");f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);f.setContentPane(a.root);a.celebration=new Celebration();f.setGlassPane(a.celebration);f.setSize(1280,900);f.setMinimumSize(new Dimension(1150,720));f.setLocationRelativeTo(null);f.setVisible(true);
        }catch(Exception ex){throw new RuntimeException(ex);}});}
}
