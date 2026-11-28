import modrinth.Project;
import modrinth.Version;
import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Device;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Label;

public class ModCard extends Composite {
    private Device device;
    private Version version;
    private Project project;

    public ModCard(Composite parent, int style) {
        super(parent, style);
    }

    public ModCard(Composite parent, int style, Device device, Version version, Project project) {
        super(parent, style);

        this.device = device;
        this.version = version;
        this.project = project;

        GridLayout layout = new GridLayout();
        layout.numColumns = 3;
        this.setLayout(layout);
        
        GridData gridData;

        Image icon = new Image(device, project.icon);
        Label iconLabel = new Label(this, SWT.NONE);
        iconLabel.setImage(icon);
        iconLabel.pack();
    }
}
