import modrinth.Project;
import modrinth.Version;
import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.AutoscalingMode;
import org.eclipse.swt.graphics.Device;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Label;

/**
 * A card for displaying basic mod information.
 *
 * @author Ash Bullock
 * @author Thaddeus Schelp
 */
public class ModCard extends Composite {
    /**
     * Creates a mod card for the given version and project.
     * @param parent The parent composite
     * @param style The style of the composite
     * @param device The device to use for creating the image
     * @param version The version of the mod
     * @param project The project of the mod
     */
    public ModCard(Composite parent, int style, Device device, Version version, Project project) {
        super(parent, style);

        GridLayout layout = new GridLayout();
        layout.numColumns = 2;
        this.setLayout(layout);
        
        GridData gridData;

        Image icon = new Image(device, project.icon);
        Label iconLabel = new Label(this, SWT.None);
        iconLabel.setImage(icon);
        iconLabel.setAutoscalingMode(AutoscalingMode.ENABLED);
        gridData = new GridData();
        gridData.heightHint = 50;
        gridData.widthHint = 50;
        gridData.verticalSpan = 2;
        iconLabel.setLayoutData(gridData);
        iconLabel.pack();

        Label modLabel = new Label(this, SWT.None);
        modLabel.setText(project.title);
        gridData = new GridData();
        modLabel.setLayoutData(gridData);
        modLabel.pack();

        if (version.name != null) {
            Label versionLabel = new Label(this, SWT.None);
            versionLabel.setText(version.name);
            gridData = new GridData();
            versionLabel.setLayoutData(gridData);
            versionLabel.setForeground(device.getSystemColor(SWT.COLOR_TITLE_INACTIVE_FOREGROUND));
            versionLabel.pack();
        }
    }
}
