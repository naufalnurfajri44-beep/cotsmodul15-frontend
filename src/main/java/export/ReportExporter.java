package export;

import javax.swing.table.TableModel;
import java.io.File;

public interface ReportExporter {
    void export(TableModel model, File outputFile) throws Exception;
}
