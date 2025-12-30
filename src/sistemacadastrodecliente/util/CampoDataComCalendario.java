package sistemacadastrodecliente.util;


import com.toedter.calendar.JCalendar;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.Insets;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFormattedTextField;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.text.MaskFormatter;
import sistemacadastrodecliente.view.temas.TemaEnum;

public class CampoDataComCalendario extends JPanel {

    
    private final JFormattedTextField tfData;
    private final JButton btnCalendario;

    private final DateTimeFormatter formatter =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public CampoDataComCalendario() {
        setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0));

        tfData = criarCampoComMascara();
        btnCalendario = new JButton("📅");
        btnCalendario.setMargin(new Insets(2, 6, 2, 6));

        add(tfData);
        add(btnCalendario);

        configurarCalendario();
    }

    // ================= MÁSCARA =================
    private JFormattedTextField criarCampoComMascara() {
        try {
            MaskFormatter mask = new MaskFormatter("##/##/####");
            mask.setPlaceholderCharacter('_');

            JFormattedTextField tf = new JFormattedTextField(mask);
            tf.setColumns(10);
            tf.setFocusLostBehavior(JFormattedTextField.COMMIT);

            return tf;
        } catch (ParseException e) {
            throw new RuntimeException("Erro ao criar máscara de data", e);
        }
    }

    // ================= CALENDÁRIO =================
    private void configurarCalendario() {
        btnCalendario.addActionListener(e -> {
            JDialog dialog = new JDialog(
                    SwingUtilities.getWindowAncestor(this),
                    "Selecionar Data",
                    Dialog.ModalityType.APPLICATION_MODAL
            );

            JCalendar calendar = new JCalendar();

            // Se já existir data, carrega no calendário
            LocalDate atual = getDate();
            if (atual != null) {
                calendar.setDate(Date.from(
                        atual.atStartOfDay(ZoneId.systemDefault()).toInstant()
                ));
            }

            calendar.addPropertyChangeListener("calendar", evt -> {
                Date date = calendar.getDate();
                LocalDate localDate = date.toInstant()
                        .atZone(ZoneId.systemDefault())
                        .toLocalDate();

                setDate(localDate);
                dialog.dispose();
            });

            dialog.add(calendar);
            dialog.pack();
            dialog.setLocationRelativeTo(this);
            dialog.setVisible(true);
        });
    }

    // ================= API PÚBLICA =================
    public void setDate(LocalDate date) {
        if (date != null) {
            tfData.setValue(null);
            tfData.setText(date.format(formatter));
        } else {
            tfData.setValue(null);
        }
    }

    public LocalDate getDate() {
        try {
            String texto = tfData.getText();
            if (texto.contains("_") || texto.isBlank()) return null;
            return LocalDate.parse(texto, formatter);
        } catch (Exception e) {
            return null;
        }
    }

    // ================= TEMA =================
    public void aplicarTema(TemaEnum tema) {
        setBackground(tema.getBackground());
        tfData.setBackground(tema.getBackground());
        tfData.setForeground(tema.getForeground());
        btnCalendario.setBackground(tema.getBackground());
        btnCalendario.setForeground(tema.getForeground());
    }
}