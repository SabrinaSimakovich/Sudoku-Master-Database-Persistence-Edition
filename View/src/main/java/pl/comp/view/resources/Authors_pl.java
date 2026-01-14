package pl.comp.view.resources;

import java.util.ListResourceBundle;

public class Authors_pl extends ListResourceBundle {
    @Override
    protected Object[][] getContents() {
        return new Object[][]{
                {"authors", new String[]{
                        "Anastasiya Danilenka",
                        "Sabryna Simakovich"
                }}
        };
    }
}
