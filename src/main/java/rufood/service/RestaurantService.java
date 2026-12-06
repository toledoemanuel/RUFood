// Autor: Lucas de Castro Rocha
// Matrícula: 202576026

package rufood.service;

import rufood.exception.InvalidStatusTransitionException;
import rufood.exception.ValidationException;
import rufood.model.menus.MenuItem;
import rufood.model.menus.MenuSection;
import rufood.model.orders.Coupon;
import rufood.model.orders.Order;
import rufood.model.users.Customer;
import rufood.model.users.FoodType;
import rufood.model.users.Rating;
import rufood.model.users.Restaurant;
import rufood.persistence.OrderRepository;
import rufood.persistence.UserRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class RestaurantService {
    private UserRepository userRepository;
    private OrderRepository orderRepository;

    public RestaurantService(UserRepository userRepository, OrderRepository orderRepository) throws ValidationException {
        if (userRepository == null || orderRepository == null) {
            throw new ValidationException("Os repositórios de usuário e pedido não podem ser nulos.");
        }
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
    }

    public List<Restaurant> searchByName(String name) {
        // lê todos os usuários, filtra os que sao Restaurant e adiciona nessa lista
        List<Restaurant> allRestaurants = userRepository.findRestaurants();

        // se a busca for nula ou só espaços em branco, retorna todos os restaurantes
        if (name == null || name.isBlank()) {
            return allRestaurants;
        }

        String query = name.trim().toLowerCase();
        List<Restaurant> result = new ArrayList<>();
        for (Restaurant restaurant : allRestaurants) {
            // evita NullPointerException e verifica se o nome contém o trecho pesquisado (não precisa escrever o nome do restaurante inteiro)
            if (restaurant.getName() != null && restaurant.getName().toLowerCase().contains(query)) {
                result.add(restaurant);
            }
        }
        return result;
    }

    public List<Restaurant> searchByFoodType(FoodType foodType) {
        // lê todos os usuários, filtra os que sao Restaurant e adiciona nessa lista
        List<Restaurant> allRestaurants = userRepository.findRestaurants();

        // se nenhum tipo for informado, retorna todos os restaurantes
        if (foodType == null) {
            return allRestaurants;
        }

        List<Restaurant> result = new ArrayList<>();
        for (Restaurant restaurant : allRestaurants) 
        {
            if (restaurant.getFoodType() == foodType) {
                result.add(restaurant);
            }
        }
        return result;
    }

    public boolean isAcceptingOrders(Restaurant restaurant) {
        if (restaurant == null || !restaurant.isOpen()) {
            return false;
        }
        int activeOrders = orderRepository.countActiveOrders(restaurant);
        return activeOrders < restaurant.getMaxActiveOrders();
    }

    public void addMenuItem(Restaurant restaurant, MenuSection section, MenuItem item) throws ValidationException {
        if (restaurant == null) {
            throw new ValidationException("Restaurante inválido.");
        }
        if (section == null) {
            throw new ValidationException("Seção do cardápio inválida.");
        }
        if (item == null) {
            throw new ValidationException("Item do cardápio inválido.");
        }

        // busca a posição da seção no cardápio usando o equals do MenuSection (compara pelo nome normalizado)
        List<MenuSection> sections = restaurant.getMenu().getSections();
        int sectionIndex = sections.indexOf(section);

        if (sectionIndex == -1) {
            // se a seção ainda não existe no cardápio, adiciona o item nela e cadastra a nova seção no menu
            section.addItem(item);
            restaurant.getMenu().addSection(section);
        } else {
            // se a seção já existe, busca a seção com o mesmo nome pelo índice e adiciona o item, impedindo itens duplicados
            sections.get(sectionIndex).addItem(item);
        }
        // persiste o restaurante atualizado no arquivo para salvar o novo estado do cardápio
        userRepository.save(restaurant);
    }

    public void updateMenuItem(Restaurant restaurant, MenuItem item) throws ValidationException {
        if (restaurant == null) {
            throw new ValidationException("Restaurante inválido.");
        }
        if (item == null) {
            throw new ValidationException("Item do cardápio inválido.");
        }

        //percorre todas as seções procurando o item pelo ID (equals do MenuItem)
        for (MenuSection section : restaurant.getMenu().getSections()) {
            List<MenuItem> items = section.getItems();
            int index = items.indexOf(item);
            if (index != -1) {
                MenuItem existing = items.get(index);
                existing.setName(item.getName());
                existing.setDescription(item.getDescription());
                existing.setPrice(item.getPrice());
                existing.setAvailable(item.isAvailable());

                userRepository.save(restaurant);
                return;
            }
        }

        // caso realize a busca e não ache o item com ID correspondente
        throw new ValidationException("Item não encontrado no cardápio do restaurante.");
    }

    public void removeMenuItem(Restaurant restaurant, MenuItem item) throws ValidationException {
        if (restaurant == null) {
            throw new ValidationException("Restaurante inválido.");
        }
        if (item == null) {
            throw new ValidationException("Item do cardápio inválido.");
        }
        //percorre todas as seções procurando o item pelo ID (equals do MenuItem)
        for (MenuSection section : restaurant.getMenu().getSections()) {
            if (section.getItems().contains(item)) {
                section.removeItem(item);
                userRepository.save(restaurant);
                return;
            }
        }

        // caso realize a busca e não ache o item com ID correspondente
        throw new ValidationException("Item não encontrado no cardápio do restaurante.");
    }

    public void createCoupon(Restaurant restaurant, Coupon coupon) throws ValidationException {
        if (restaurant == null) {
            throw new ValidationException("Restaurante inválido.");
        }
        if(coupon == null){
            throw new ValidationException("Cupom inválido.");
        }
        if(!coupon.isValid(LocalDate.now())){
            throw new ValidationException("Validade do cupom expirada.");
        }
        restaurant.addCoupon(coupon);
        userRepository.save(restaurant);
    }

    public Coupon findCoupon(Restaurant restaurant, String code) throws ValidationException{
        if (restaurant == null) {
            throw new ValidationException("Restaurante inválido.");
        }
        return restaurant.findCoupon(code);
    }

    public List<Coupon> getCoupons(Restaurant restaurant) throws ValidationException{
        if (restaurant == null) {
            throw new ValidationException("Restaurante inválido.");
        }
        return restaurant.getCoupons();
    }

    public void rateRestaurant(Customer customer, Order order, int stars, String comment)
            throws ValidationException, InvalidStatusTransitionException {
        if (customer == null || order == null) {
            throw new ValidationException("Cliente e pedido são obrigatórios.");
        }
        Rating rating = new Rating(customer, stars, comment);
        order.setRestaurantRating(rating);
        order.getRestaurant().addRating(rating);

        // persiste nos dois repositórios porque pedido e lista de avaliações do restaurante mudaram
        orderRepository.save(order);
        userRepository.save(order.getRestaurant());
    }
}
