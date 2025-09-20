package com.banco.example;

import com.banco.example.dominio.ProductoDto;
import com.banco.example.entity.Producto;
import com.banco.example.services.ProductoService;
import com.banco.example.services.ProductoServiceImpl;
import com.banco.example.util.JpaUtil;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Optional;

public class HibernateCrudService {
    public static void main(String[] args) {
        EntityManager em = JpaUtil.getEntityManager();

        ProductoService service = new ProductoServiceImpl(em);

        System.out.println("========== listar ==========");
        List<Producto> productos = service.listar();
        productos.forEach(System.out::println);

        System.out.println("========== obtener por id ==========");
        Optional<Producto> optionalProducto = service.porId(1L);
        optionalProducto.ifPresent(System.out::println);

        System.out.println("========== insertar nuevo Producto ===========");
        Producto producto = new Producto();
        producto.setNombre("Xiaomi redmi note 12");
        producto.setPrecio(445.55);
        producto.setStock(12);

        service.guardar(producto);
        System.out.println("========== insertar nuevo Producto 2===========");
        Producto producto2 = new Producto();
        producto2.setNombre("Apple Watch");
        producto2.setPrecio(755.55);
        producto2.setStock(0);

        service.guardar(producto2);
        System.out.println("Producto guardado con exito");
        service.listar().forEach(System.out::println);

        System.out.println("=========== editar Producto ==========");
        Long id = producto.getId();
        optionalProducto = service.porId(id);
        optionalProducto.ifPresent(p -> {
            p.setStock(14);
            service.guardar(p);
            System.out.println("Producto editado con exito!");
            service.listar().forEach(System.out::println);
        });

        System.out.println("========== eliminar Producto ===========");
        id = producto.getId();
        optionalProducto = service.porId(id);
        optionalProducto.ifPresent(p -> {
            service.eliminar(p.getId());
            System.out.println("Producto eliminado con exito!");
            service.listar().forEach(System.out::println);
        });

        System.out.println("========== consultas ===========");

        System.out.println("========== consultar todo ===========");
        List<Producto> productosC = em.createQuery("SELECT p FROM Producto p", Producto.class)
                .getResultList();
        productosC.forEach(System.out::println);

        System.out.println("=========== consulta por id ===========");
        Producto producto1 = em.createQuery("select p from Producto p where p.id=:id", Producto.class)
                .setParameter("id", 1L)
                .getSingleResult();
        System.out.println(producto1);

        System.out.println("=========== Buscar productos por nombre ===========");
        List<Producto> resultado = em.createQuery(
                        "SELECT p FROM Producto p WHERE p.nombre LIKE :nombre", Producto.class)
                .setParameter("nombre", "%Laptop%")
                .getResultList();
        resultado.forEach(System.out::println);

        System.out.println("=========== Consultar productos sin stock ===========");
        List<Producto> agotados = em.createQuery(
                        "SELECT p FROM Producto p WHERE p.stock = 0", Producto.class)
                .getResultList();
        agotados.forEach(System.out::println);

        System.out.println("========== consulta que prueba y devuelve objeto otro de una clase personalizada ==========");
        List<ProductoDto> productosDtos = em.createQuery("select new com.banco.example.dominio.ProductoDto(p.nombre, p.precio, p.stock) from Producto p", ProductoDto.class)
                .getResultList();
        productosDtos.forEach(System.out::println);

        em.close();
    }
}
