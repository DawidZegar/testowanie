import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

class Uzytkownik {
    private String nazwa;
    private String haslo;

    public Uzytkownik(String nazwa, String haslo) {
        this.nazwa = nazwa;
        this.haslo = haslo;
    }

    public String getNazwa() {
        return nazwa;
    }

    public String getHaslo() {
        return haslo;
    }

    public boolean czyHasloPoprawne() {
        return haslo != null && haslo.length() >= 6;
    }
}

interface RepozytoriumUzytkownikow {
    void zapiszUzytkownika(Uzytkownik u);
    int pobierzLiczbeUzytkownikow();
}

class RepozytoriumUzytkownikowImpl implements RepozytoriumUzytkownikow {
    private final List<Uzytkownik> lista = new ArrayList<>();

    @Override
    public void zapiszUzytkownika(Uzytkownik u) {
        lista.add(u);
    }

    @Override
    public int pobierzLiczbeUzytkownikow() {
        return lista.size();
    }
}

class UzytkownikController {
    private final RepozytoriumUzytkownikow repo;

    public UzytkownikController(RepozytoriumUzytkownikow repo) {
        this.repo = repo;
    }

    public boolean probaZapisania(String nazwa, String haslo) {
        if (nazwa == null || nazwa.trim().isEmpty()) return false;
        Uzytkownik u = new Uzytkownik(nazwa.trim(), haslo);
        if (!u.czyHasloPoprawne()) return false;
        repo.zapiszUzytkownika(u);
        return true;
    }

    public int ileJestUzytkownikow() {
        return repo.pobierzLiczbeUzytkownikow();
    }
}

class UzytkownikView extends JFrame {
    private final UzytkownikController controller;
    private final JTextField nazwaField = new JTextField(15);
    private final JTextField hasloField = new JTextField(15);
    private final JButton zapiszButton = new JButton("Zapisz użytkownika");
    private final JLabel wynikLabel = new JLabel(" ");

    public UzytkownikView(UzytkownikController controller) {
        this.controller = controller;
        setTitle("Aplikacja MVC - Użytkownicy");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(300, 200);
        setLayout(new BoxLayout(getContentPane(), BoxLayout.Y_AXIS));
        add(new JLabel("Nazwa użytkownika:"));
        add(nazwaField);
        add(new JLabel("Hasło:"));
        add(hasloField);
        add(zapiszButton);
        add(wynikLabel);

        zapiszButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String nazwa = nazwaField.getText();
                String haslo = hasloField.getText();
                boolean zapisano = controller.probaZapisania(nazwa, haslo);
                if (zapisano) {
                    wynikLabel.setText("Zapisano! Liczba użytkowników: " + controller.ileJestUzytkownikow());
                } else {
                    wynikLabel.setText("Błąd: sprawdź nazwę lub hasło (min 6 znaków).");
                }
            }
        });
    }
}

public class Main {
    public static void main(String[] args) {
        RepozytoriumUzytkownikow repo = new RepozytoriumUzytkownikowImpl();
        UzytkownikController controller = new UzytkownikController(repo);
        SwingUtilities.invokeLater(() -> {
            UzytkownikView view = new UzytkownikView(controller);
            view.setVisible(true);
        });
    }
}
