package vn.iotstar.service.impl;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import vn.iotstar.entity.Product;
import vn.iotstar.repository.ProductRepository;
import vn.iotstar.service.IProductService;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
public class ProductServiceImpl implements IProductService {

    private final ProductRepository productRepository;

    public ProductServiceImpl(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public <S extends Product> S save(S entity) {
        if (entity.getProductId() == null) {
            if (entity.getCreateDate() == null) {
                entity.setCreateDate(new Date());
            }
            return productRepository.save(entity);
        }
        Optional<Product> opt = productRepository.findById(entity.getProductId());
        if (opt.isPresent()) {
            Product existing = opt.get();
            if (!StringUtils.hasText(entity.getImages())) {
                entity.setImages(existing.getImages());
            }
            if (entity.getCreateDate() == null) {
                entity.setCreateDate(existing.getCreateDate());
            }
        }
        return productRepository.save(entity);
    }

    @Override
    public List<Product> findAll() {
        return productRepository.findAll();
    }

    @Override
    public List<Product> findAll(Sort sort) {
        return productRepository.findAll(sort);
    }

    @Override
    public Page<Product> findAll(Pageable pageable) {
        return productRepository.findAll(pageable);
    }

    @Override
    public Optional<Product> findById(Long id) {
        return productRepository.findById(id);
    }

    @Override
    public Optional<Product> findByProductName(String name) {
        return productRepository.findByProductName(name);
    }

    @Override
    public Optional<Product> findByProductNameIgnoreCase(String name) {
        return productRepository.findByProductNameIgnoreCase(name);
    }

    @Override
    public Optional<Product> findByCreateDate(Date createAt) {
        return productRepository.findByCreateDate(createAt);
    }

    @Override
    public List<Product> findByProductNameContaining(String name) {
        return productRepository.findByProductNameContaining(name);
    }

    @Override
    public List<Product> findByProductNameContainingIgnoreCase(String name) {
        return productRepository.findByProductNameContainingIgnoreCase(name);
    }

    @Override
    public Page<Product> findByProductNameContaining(String name, Pageable pageable) {
        return productRepository.findByProductNameContaining(name, pageable);
    }

    @Override
    public List<Product> findByCategoryId(Long categoryId) {
        return productRepository.findByCategoryCategoryId(categoryId);
    }

    @Override
    public List<Product> search(String keyword, Long categoryId) {
        boolean hasKeyword = StringUtils.hasText(keyword);
        if (categoryId != null && hasKeyword) {
            return productRepository.findByCategoryCategoryIdAndProductNameContainingIgnoreCase(
                    categoryId, keyword.trim());
        }
        if (categoryId != null) {
            return productRepository.findByCategoryCategoryId(categoryId);
        }
        if (hasKeyword) {
            return productRepository.findByProductNameContainingIgnoreCase(keyword.trim());
        }
        return productRepository.findAll(Sort.by(Sort.Direction.ASC, "productId"));
    }

    @Override
    public void delete(Product entity) {
        productRepository.delete(entity);
    }

    @Override
    public void deleteById(Long id) {
        productRepository.deleteById(id);
    }

    @Override
    public long count() {
        return productRepository.count();
    }
}
