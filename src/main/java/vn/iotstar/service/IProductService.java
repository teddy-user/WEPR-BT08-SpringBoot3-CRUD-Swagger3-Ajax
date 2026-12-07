package vn.iotstar.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import vn.iotstar.entity.Product;

import java.util.Date;
import java.util.List;
import java.util.Optional;

public interface IProductService {
    List<Product> findAll();

    List<Product> findAll(Sort sort);

    Page<Product> findAll(Pageable pageable);

    Optional<Product> findById(Long id);

    Optional<Product> findByProductName(String name);

    Optional<Product> findByProductNameIgnoreCase(String name);

    Optional<Product> findByCreateDate(Date createAt);

    List<Product> findByProductNameContaining(String name);

    List<Product> findByProductNameContainingIgnoreCase(String name);

    Page<Product> findByProductNameContaining(String name, Pageable pageable);

    List<Product> findByCategoryId(Long categoryId);

    List<Product> search(String keyword, Long categoryId);

    <S extends Product> S save(S entity);

    void delete(Product entity);

    void deleteById(Long id);

    long count();
}
