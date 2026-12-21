import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

public class PublicBank extends JFrame {
    static HashMap<String,String> pins=new HashMap<>(), names=new HashMap<>(), details=new HashMap<>();
    static HashMap<String,Double> balances=new HashMap<>();
    static HashMap<String,ArrayList<String>> history=new HashMap<>();
    static HashMap<String,ImageIcon> photos=new HashMap<>();
    static String currentAcc="";

    Color NAVY=new Color(13,33,71), BLUE=new Color(31,99,214), GREEN=new Color(16,150,100);
    Color BG=new Color(240,244,250), WHITE=Color.WHITE, GREY=new Color(100,112,130), RED=new Color(205,60,60);

    CardLayout card=new CardLayout();
    JPanel main=new JPanel(card);
    JTextField regName,regAcc,regAmt,regPhone,regVillage,regAddress,regPincode;
    JPasswordField regPin;
    JComboBox<String> regDistrict;
    JLabel photoLabel, dashName, dashBalance, dashAccount, dashDetails, dashPhoto, message;
    JTextField amtField, transferAcc, transferAmt, billAmt, rechargeNum, rechargeAmt;
    JComboBox<String> billType;
    ImageIcon selectedPhoto;
    DecimalFormat money=new DecimalFormat("#,##0.00");

    // Karnataka Districts + Pincode prefix
    String[][] karnataka={
        {"Bagalkot","587"},{"Ballari","583"},{"Belagavi","590"},{"Bengaluru Rural","562"},
        {"Bengaluru Urban","560"},{"Bidar","585"},{"Chamarajanagar","571"},{"Chikkaballapura","562"},
        {"Chikkamagaluru","577"},{"Chitradurga","577"},{"Dakshina Kannada","575"},{"Davanagere","577"},
        {"Dharwad","580"},{"Gadag","582"},{"Hassan","573"},{"Haveri","581"},{"Kalaburagi","585"},
        {"Kodagu","571"},{"Kolar","563"},{"Koppal","583"},{"Mandya","571"},{"Mysuru","570"},
        {"Raichur","584"},{"Ramanagara","562"},{"Shivamogga","577"},{"Tumakuru","572"},
        {"Udupi","576"},{"Uttara Kannada","581"},{"Vijayanagara","583"},{"Vijayapura","586"},{"Yadgir","585"}
    };

    public PublicBank(){
        setTitle("PUBLIC BANK | Karnataka");
        setSize(1100,780); setMinimumSize(new Dimension(950,680));
        setDefaultCloseOperation(EXIT_ON_CLOSE); setLocationRelativeTo(null);
        main.add(registerPanel(),"register");
        main.add(detailsPanel(),"details");
        main.add(dashboardPanel(),"dashboard");
        add(main); card.show(main,"register"); setVisible(true);
    }

    JLabel heading(String t,int s){ JLabel l=new JLabel(t); l.setFont(new Font("Segoe UI",Font.BOLD,s)); l.setForeground(NAVY); return l; }
    JLabel label(String t){ JLabel l=new JLabel(t); l.setFont(new Font("Segoe UI",Font.BOLD,13)); l.setForeground(NAVY); return l; }
    JTextField field(){ JTextField f=new JTextField(); f.setFont(new Font("Segoe UI",Font.PLAIN,14));
        f.setPreferredSize(new Dimension(260,40));
        f.setBorder(new CompoundBorder(new LineBorder(new Color(210,220,238),1,true),new EmptyBorder(5,12,5,12))); return f; }
    JButton button(String t,Color c){ JButton b=new JButton(t); b.setFont(new Font("Segoe UI",Font.BOLD,13));
        b.setForeground(WHITE); b.setBackground(c); b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR)); b.setBorder(new EmptyBorder(12,20,12,20)); return b; }
    JPanel box(){ JPanel p=new JPanel(); p.setBackground(WHITE);
        p.setBorder(new CompoundBorder(new LineBorder(new Color(222,230,242),1,true),new EmptyBorder(20,20,20,20))); return p; }
    double getAmount(String v){ double a=Double.parseDouble(v.trim()); if(a<=0) throw new IllegalArgumentException(); return a; }
    void error(String t){ JOptionPane.showMessageDialog(this,t,"PUBLIC BANK",JOptionPane.ERROR_MESSAGE); }
    void success(String t){ message.setForeground(GREEN); message.setText(t); }
    void record(String t){ history.get(currentAcc).add(new Date()+" | "+t); }

    // 1. REGISTRATION ONLY - FIRST INTERFACE
    JPanel registerPanel(){
        JPanel root=new JPanel(new BorderLayout()); root.setBackground(BG);
        JPanel left=new JPanel(); left.setBackground(NAVY); left.setPreferredSize(new Dimension(340,0));
        left.setLayout(new BoxLayout(left,BoxLayout.Y_AXIS)); left.setBorder(new EmptyBorder(50,35,50,35));
        JLabel logo=new JLabel("PB"); logo.setFont(new Font("Segoe UI",Font.BOLD,60)); logo.setForeground(WHITE);
        JLabel title=new JLabel("PUBLIC BANK"); title.setFont(new Font("Segoe UI",Font.BOLD,30)); title.setForeground(WHITE);
        JLabel sub=new JLabel("<html><font color='#FFC847'><b>KARNATAKA SMART BANKING</b></font><br><br><font color='white'>Open your account in 2 minutes.<br>Secure • Simple • Digital</font></html>");
        left.add(logo); left.add(title); left.add(Box.createVerticalStrut(15)); left.add(sub);

        JPanel right=new JPanel(new BorderLayout(15,15)); right.setBackground(BG); right.setBorder(new EmptyBorder(25,30,25,30));
        JPanel top=new JPanel(); top.setOpaque(false); top.setLayout(new BoxLayout(top,BoxLayout.Y_AXIS));
        top.add(heading("Create Your Account",28));
        JLabel s=new JLabel("State auto-detected: Karnataka"); s.setForeground(GREEN); s.setFont(new Font("Segoe UI",Font.BOLD,13)); top.add(s);

        JPanel form=box(); form.setLayout(new GridLayout(0,2,16,10));
        regName=field(); regAcc=field(); regPin=new JPasswordField(); regPin.setPreferredSize(new Dimension(260,40));
        regAmt=field(); regPhone=field(); regVillage=field(); regAddress=field(); regPincode=field();
        regDistrict=new JComboBox<>(); for(String[] d:karnataka) regDistrict.addItem(d[0]);
        regDistrict.setPreferredSize(new Dimension(260,40));
        // Auto pincode on district select
        regDistrict.addActionListener(e->{
            int i=regDistrict.getSelectedIndex();
            regPincode.setText(karnataka[i][1]);
            regPincode.setToolTipText("Complete your 6-digit pincode for "+karnataka[i][0]);
        });
        regDistrict.setSelectedItem("Mysuru"); // default near you

        add(form,"Full Name *",regName); add(form,"Account Number *",regAcc);
        add(form,"Create PIN (4-6 digits) *",regPin); add(form,"Initial Deposit (Rs.) *",regAmt);
        add(form,"Mobile Number *",regPhone); add(form,"State",new JLabel("Karnataka (Auto)"));
        add(form,"District *",regDistrict); add(form,"Village / Town *",regVillage);
        add(form,"Home Address *",regAddress); add(form,"Pincode *",regPincode);

        JPanel photoBox=box(); photoBox.setLayout(new FlowLayout(FlowLayout.LEFT,15,5));
        photoLabel=new JLabel("No Photo",SwingConstants.CENTER); photoLabel.setPreferredSize(new Dimension(90,90));
        photoLabel.setBorder(new LineBorder(NAVY,2));
        JButton upload=button("UPLOAD PHOTO",BLUE);
        upload.addActionListener(e->{ JFileChooser c=new JFileChooser();
            if(c.showOpenDialog(this)==JFileChooser.APPROVE_OPTION){
                Image img=new ImageIcon(c.getSelectedFile().getAbsolutePath()).getImage().getScaledInstance(90,90,Image.SCALE_SMOOTH);
                selectedPhoto=new ImageIcon(img); photoLabel.setIcon(selectedPhoto); photoLabel.setText("");
            }});
        photoBox.add(photoLabel); photoBox.add(upload);

        JButton create=button("CREATE ACCOUNT  →",GREEN); create.setPreferredSize(new Dimension(260,50));
        create.addActionListener(e->doRegister());
        JPanel bottom=new JPanel(new FlowLayout(FlowLayout.RIGHT)); bottom.setOpaque(false); bottom.add(create);

        JPanel center=new JPanel(new BorderLayout(10,12)); center.setOpaque(false);
        center.add(form,BorderLayout.CENTER); center.add(photoBox,BorderLayout.SOUTH);
        right.add(top,BorderLayout.NORTH); right.add(new JScrollPane(center),BorderLayout.CENTER); right.add(bottom,BorderLayout.SOUTH);
        root.add(left,BorderLayout.WEST); root.add(right,BorderLayout.CENTER);
        return root;
    }
    void add(JPanel p,String l,JComponent f){ p.add(label(l)); p.add(f); }

    void doRegister(){
        try{
            String name=regName.getText().trim(), acc=regAcc.getText().trim(), pin=new String(regPin.getPassword());
            String phone=regPhone.getText().trim(), village=regVillage.getText().trim(), addr=regAddress.getText().trim(), pinCode=regPincode.getText().trim();
            String district=(String)regDistrict.getSelectedItem();
            if(name.isEmpty()||acc.isEmpty()||phone.isEmpty()||village.isEmpty()||addr.isEmpty()){error("Fill all * fields");return;}
            if(!pin.matches("\\d{4,6}")){error("PIN must be 4-6 digits");return;}
            if(pins.containsKey(acc)){error("Account already exists");return;}
            if(!phone.matches("\\d{10}")){error("Enter 10-digit mobile");return;}
            if(!pinCode.matches("\\d{6}")){error("Enter full 6-digit pincode");return;}
            double amt=getAmount(regAmt.getText());
            pins.put(acc,pin); names.put(acc,name); balances.put(acc,amt);
            details.put(acc,"District: "+district+", Karnataka | Village: "+village+" | Address: "+addr+" | Pincode: "+pinCode+" | Phone: "+phone);
            if(selectedPhoto!=null) photos.put(acc,selectedPhoto);
            ArrayList<String> list=new ArrayList<>(); list.add("Account Created | Rs. "+money.format(amt)); history.put(acc,list);
            currentAcc=acc; updateDetails(); card.show(main,"details");
        }catch(Exception e){ error("Enter valid initial deposit"); }
    }

    // 2. CUSTOMER + BANK DETAILS
    JPanel detailsPanel(){
        JPanel root=new JPanel(new BorderLayout(20,20)); root.setBackground(BG); root.setBorder(new EmptyBorder(30,40,30,40));
        root.add(heading("Account Created Successfully ✓",28),BorderLayout.NORTH);
        JPanel center=new JPanel(new GridLayout(1,2,20,20)); center.setOpaque(false);

        JPanel cust=box(); cust.setLayout(new BoxLayout(cust,BoxLayout.Y_AXIS));
        dashPhoto=new JLabel("No Photo",SwingConstants.CENTER); dashPhoto.setPreferredSize(new Dimension(110,110)); dashPhoto.setBorder(new LineBorder(NAVY,2));
        dashName=heading("Hello",22); dashAccount=new JLabel(); dashDetails=new JLabel();
        cust.add(heading("👤 Customer Details",18)); cust.add(Box.createVerticalStrut(15));
        cust.add(dashPhoto); cust.add(Box.createVerticalStrut(10)); cust.add(dashName); cust.add(dashAccount); cust.add(Box.createVerticalStrut(10)); cust.add(dashDetails);

        JPanel bank=box(); bank.setLayout(new BoxLayout(bank,BoxLayout.Y_AXIS));
        bank.add(heading("🏦 Bank Details",18)); bank.add(Box.createVerticalStrut(15));
        bank.add(new JLabel("<html><b>Bank:</b> PUBLIC BANK<br><b>Branch:</b> Karnataka Main Branch<br><b>IFSC:</b> PUBK0001234<br><b>Account Type:</b> Savings<br><b>State:</b> Karnataka<br><br><b>Services:</b> Deposit, Withdraw,<br>Transfer, Bill Pay, Recharge, Statement</html>"));

        center.add(cust); center.add(bank);
        JButton next=button("GO TO DASHBOARD  →",GREEN); next.addActionListener(e->{updateDashboard();card.show(main,"dashboard");});
        JPanel bottom=new JPanel(new FlowLayout(FlowLayout.RIGHT)); bottom.setOpaque(false); bottom.add(next);
        root.add(center,BorderLayout.CENTER); root.add(bottom,BorderLayout.SOUTH);
        return root;
    }
    void updateDetails(){
        dashName.setText(names.get(currentAcc)); dashAccount.setText("Account: "+currentAcc+" | Balance: Rs. "+money.format(balances.get(currentAcc)));
        dashDetails.setText("<html>"+details.get(currentAcc).replace(" | ","<br>")+"</html>");
        if(photos.containsKey(currentAcc)){dashPhoto.setIcon(photos.get(currentAcc));dashPhoto.setText("");}
    }

    // 3. DASHBOARD - ALL BANK PROCESSES
    JPanel dashboardPanel(){
        JPanel root=new JPanel(new BorderLayout()); root.setBackground(BG);
        JPanel header=new JPanel(new BorderLayout()); header.setBackground(NAVY); header.setBorder(new EmptyBorder(16,25,16,25));
        JLabel b=new JLabel("PUBLIC BANK"); b.setForeground(WHITE); b.setFont(new Font("Segoe UI",Font.BOLD,24));
        JButton logout=button("LOGOUT",RED); logout.addActionListener(e->card.show(main,"register"));
        header.add(b,BorderLayout.WEST); header.add(logout,BorderLayout.EAST);

        JPanel content=new JPanel(new BorderLayout(15,15)); content.setBackground(BG); content.setBorder(new EmptyBorder(20,25,20,25));
        JPanel bal=new JPanel(); bal.setLayout(new BoxLayout(bal,BoxLayout.Y_AXIS)); bal.setBackground(BLUE); bal.setBorder(new EmptyBorder(20,25,20,25));
        JLabel bt=new JLabel("TOTAL AVAILABLE BALANCE"); bt.setForeground(WHITE);
        dashBalance=new JLabel("Rs. 0.00"); dashBalance.setFont(new Font("Segoe UI",Font.BOLD,34)); dashBalance.setForeground(WHITE);
        bal.add(bt); bal.add(dashBalance);

        JPanel actions=new JPanel(new GridLayout(2,3,15,15)); actions.setOpaque(false);
        amtField=field(); transferAcc=field(); transferAmt=field(); billAmt=field(); rechargeNum=field(); rechargeAmt=field();
        billType=new JComboBox<>(new String[]{"Electricity Bill","Water Bill","Gas Bill","Internet Bill","DTH Recharge"});

        actions.add(cardBox("💰 DEPOSIT",amtField,"DEPOSIT",GREEN,this::doDeposit));
        actions.add(cardBox("🏧 WITHDRAW",new JLabel("Enter amount in popup"),"WITHDRAW",RED,this::doWithdraw));
        // Transfer
        JPanel tr=box(); tr.setLayout(new BoxLayout(tr,BoxLayout.Y_AXIS)); tr.add(heading("↗ TRANSFER",16));
        tr.add(label("Receiver Account")); tr.add(transferAcc); tr.add(label("Amount")); tr.add(transferAmt);
        JButton tb=button("TRANSFER",BLUE); tb.addActionListener(e->doTransfer()); tr.add(Box.createVerticalStrut(8)); tr.add(tb); actions.add(tr);
        // Bill
        JPanel bl=box(); bl.setLayout(new BoxLayout(bl,BoxLayout.Y_AXIS)); bl.add(heading("🧾 BILL PAYMENT",16));
        bl.add(billType); bl.add(label("Amount")); bl.add(billAmt);
        JButton bb=button("PAY BILL",BLUE); bb.addActionListener(e->doBillPay()); bl.add(Box.createVerticalStrut(8)); bl.add(bb); actions.add(bl);
        // Recharge
        JPanel rc=box(); rc.setLayout(new BoxLayout(rc,BoxLayout.Y_AXIS)); rc.add(heading("📱 RECHARGE",16));
        rc.add(label("Mobile Number")); rc.add(rechargeNum); rc.add(label("Amount")); rc.add(rechargeAmt);
        JButton rb=button("RECHARGE",GREEN); rb.addActionListener(e->doRecharge()); rc.add(Box.createVerticalStrut(8)); rc.add(rb); actions.add(rc);
        actions.add(cardBox("📄 STATEMENT",new JLabel("View all transactions"),"VIEW STATEMENT",NAVY,this::showStatement));

        message=new JLabel("Welcome to PUBLIC BANK!"); message.setFont(new Font("Segoe UI",Font.BOLD,14)); message.setForeground(GREEN);
        content.add(bal,BorderLayout.NORTH); content.add(actions,BorderLayout.CENTER); content.add(message,BorderLayout.SOUTH);
        root.add(header,BorderLayout.NORTH); root.add(new JScrollPane(content),BorderLayout.CENTER);
        return root;
    }
    JPanel cardBox(String t,JComponent in,String btn,Color c,Runnable r){
        JPanel p=box(); p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS)); p.add(heading(t,16));
        p.add(Box.createVerticalStrut(12)); p.add(in); p.add(Box.createVerticalStrut(12));
        JButton b=button(btn,c); b.addActionListener(e->r.run()); p.add(b); return p;
    }
    void updateDashboard(){ dashBalance.setText("Rs. "+money.format(balances.get(currentAcc))); }

    void doDeposit(){ try{double a=getAmount(amtField.getText()); balances.put(currentAcc,balances.get(currentAcc)+a);
        record("Deposited Rs. "+money.format(a)); amtField.setText(""); updateDashboard(); success("✓ Money deposited successfully!");}
        catch(Exception e){error("Enter valid amount");} }
    void doWithdraw(){ try{String v=JOptionPane.showInputDialog(this,"Enter withdrawal amount:"); if(v==null)return;
        double a=getAmount(v); if(a>balances.get(currentAcc)){error("Insufficient balance");return;}
        balances.put(currentAcc,balances.get(currentAcc)-a); record("Withdrawn Rs. "+money.format(a)); updateDashboard(); success("✓ Withdrawal successful!");}
        catch(Exception e){error("Enter valid amount");} }
    void doTransfer(){ try{String r=transferAcc.getText().trim(); double a=getAmount(transferAmt.getText());
        if(!pins.containsKey(r)){error("Receiver does not exist");return;} if(r.equals(currentAcc)){error("Cannot transfer to self");return;}
        if(a>balances.get(currentAcc)){error("Insufficient balance");return;}
        balances.put(currentAcc,balances.get(currentAcc)-a); balances.put(r,balances.get(r)+a);
        record("Transferred Rs. "+money.format(a)+" to "+r); history.get(r).add(new Date()+" | Received Rs. "+money.format(a)+" from "+currentAcc);
        transferAcc.setText(""); transferAmt.setText(""); updateDashboard(); success("✓ Transfer successful!");}
        catch(Exception e){error("Enter valid transfer details");} }
    void doBillPay(){ try{double a=getAmount(billAmt.getText()); if(a>balances.get(currentAcc)){error("Insufficient balance");return;}
        String t=billType.getSelectedItem().toString(); balances.put(currentAcc,balances.get(currentAcc)-a);
        record(t+" paid Rs. "+money.format(a)); billAmt.setText(""); updateDashboard(); success("✓ Bill paid successfully!");}
        catch(Exception e){error("Enter valid amount");} }
    void doRecharge(){ try{String n=rechargeNum.getText().trim(); if(!n.matches("\\d{10}")){error("Enter 10-digit mobile");return;}
        double a=getAmount(rechargeAmt.getText()); if(a>balances.get(currentAcc)){error("Insufficient balance");return;}
        balances.put(currentAcc,balances.get(currentAcc)-a); record("Recharge Rs. "+money.format(a)+" for "+n);
        rechargeNum.setText(""); rechargeAmt.setText(""); updateDashboard(); success("✓ Recharge successful!");}
        catch(Exception e){error("Enter valid details");} }
    void showStatement(){
        StringBuilder sb=new StringBuilder("PUBLIC BANK - STATEMENT\n--------------------------------\n");
        sb.append("Name: ").append(names.get(currentAcc)).append("\nAccount: ").append(currentAcc)
          .append("\n").append(details.get(currentAcc)).append("\nBalance: Rs. ").append(money.format(balances.get(currentAcc))).append("\n\n");
        ArrayList<String> list=history.get(currentAcc);
        for(int i=list.size()-1;i>=0;i--) sb.append(list.get(i)).append("\n");
        JTextArea area=new JTextArea(sb.toString()); area.setEditable(false); area.setFont(new Font("Monospaced",Font.PLAIN,12));
        JOptionPane.showMessageDialog(this,new JScrollPane(area),"STATEMENT",JOptionPane.INFORMATION_MESSAGE);
    }
    public static void main(String[] args){ SwingUtilities.invokeLater(PublicBank::new); }
}