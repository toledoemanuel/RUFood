// Autor: Lucas de Castro Rocha
// Matrícula: 202576026

package rufood.model.menus;

import rufood.exception.ValidationException;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Menu implements Serializable {
    private static final long serialVersionUID = 1L;

    private List<MenuSection> sections;

    public Menu(){
        this.sections = new ArrayList<>();
    }

    public List<MenuSection> getSections(){
        return this.sections;
    }

    public void addSection(MenuSection section) throws ValidationException{
        if(section == null){
            throw new ValidationException("A seção não pode ser nula.");
        }
        if(this.sections.contains(section)){
            throw new ValidationException("Já existe uma seção com esse nome no cardápio.");
        }
        this.sections.add(section);
    }

    public void removeSection(MenuSection section){
        this.sections.remove(section);
    }

    public List<MenuItem> getDailySpecials(){
        List<MenuItem> dailySpecials = new ArrayList<>();
        for(MenuSection sections : this.sections){
            for(MenuItem item : sections.getItems()){
                if(item.isDailySpecial() && item.isAvailable() && !dailySpecials.contains(item)){
                    dailySpecials.add(item);
                }
            }
        }
        return dailySpecials;
    }

    public List<MenuItem> getAvailableItems(){
        List<MenuItem> availableItems = new ArrayList<>();
        for(MenuSection sections : this.sections){
            for(MenuItem item : sections.getItems()){
                if(item.isAvailable() && !availableItems.contains(item)){
                    availableItems.add(item);
                }
            }
        }
        return availableItems;
    }

    public MenuItem findItem (String id){
        if (id == null || id.isBlank()) {
            return null;
        }
        for(MenuSection sections : this.sections){
            for(MenuItem item : sections.getItems()){
                if(Objects.equals(item.getId(), id)){
                    return item;
                }
            }
        }
        return null;
    }
}
