package com.jesper.controller;

import com.jesper.mapper.ItemCategoryMapper;
import com.jesper.model.ItemCategory;
import com.jesper.util.DateUtil;
import com.jesper.util.PageUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.ui.Model;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

public class ItemCategoryControllerTest {

    @InjectMocks
    private ItemCategoryController itemCategoryController;

    @Mock
    private ItemCategoryMapper itemCategoryMapper;

    @Mock
    private Model model;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testItemCategoryManage_ReturnsCorrectViewName() {
        // Arrange
        ItemCategory itemCategory = new ItemCategory();
        itemCategory.setName("电子产品");

        List<ItemCategory> categoryList = new ArrayList<>();
        ItemCategory cat1 = new ItemCategory();
        cat1.setId(1);
        cat1.setName("手机");
        cat1.setCreated(new Date());
        categoryList.add(cat1);

        when(itemCategoryMapper.count(any(ItemCategory.class))).thenReturn(1);
        when(itemCategoryMapper.list(any(ItemCategory.class))).thenReturn(categoryList);

        // Act
        String viewName = itemCategoryController.itemCategoryManage(itemCategory, 1, 0, 0, model);

        // Assert
        assertThat(viewName).isEqualTo("item/itemCategoryManage");
    }

    @Test
    void testItemCategoryManage_WithPagination_ShouldSetPageHTML() {
        // Arrange
        ItemCategory itemCategory = new ItemCategory();
        itemCategory.setName("服装");

        List<ItemCategory> categoryList = new ArrayList<>();
        ItemCategory cat1 = new ItemCategory();
        cat1.setId(2);
        cat1.setName("T恤");
        cat1.setCreated(new Date());
        categoryList.add(cat1);

        when(itemCategoryMapper.count(any(ItemCategory.class))).thenReturn(1);
        when(itemCategoryMapper.list(any(ItemCategory.class))).thenReturn(categoryList);

        // Act
        String viewName = itemCategoryController.itemCategoryManage(itemCategory, 1, 20, 0, model);

        // Assert
        verify(model).addAttribute(eq("pageHTML"), anyString());
    }

    @Test
    void testItemCategoryManage_WhenPageSizeIsZero_ShouldUseDefaultPageSize() {
        // Arrange
        ItemCategory itemCategory = new ItemCategory();
        itemCategory.setName("书籍");

        List<ItemCategory> categoryList = new ArrayList<>();
        ItemCategory cat1 = new ItemCategory();
        cat1.setId(3);
        cat1.setName("小说");
        cat1.setCreated(new Date());
        categoryList.add(cat1);

        when(itemCategoryMapper.count(any(ItemCategory.class))).thenReturn(1);
        when(itemCategoryMapper.list(any(ItemCategory.class))).thenReturn(categoryList);

        // Act
        itemCategoryController.itemCategoryManage(itemCategory, 1, 0, 0, model);

        // Assert
        verify(itemCategoryMapper).list(argThat((ItemCategory ic) -> ic.getEnd() == 20));
    }

    @Test
    void testItemCategoryEditGet_WhenIdExists_ShouldAddCategoryToModel() {
        // Arrange
        ItemCategory itemCategory = new ItemCategory();
        itemCategory.setId(1);

        ItemCategory expected = new ItemCategory();
        expected.setId(1);
        expected.setName("家电");
        expected.setCreated(new Date());

        when(itemCategoryMapper.findById(any(ItemCategory.class))).thenReturn(expected);

        // Act
        String view = itemCategoryController.itemCategoryEditGet(model, itemCategory);

        // Assert
        verify(model).addAttribute(eq("itemCategory"), eq(expected));
        assertThat(view).isEqualTo("item/itemCategoryEdit");
    }

    @Test
    void testItemCategoryEditPost_WhenNoExistingName_ShouldInsertNewCategory() {
        // Arrange
        ItemCategory itemCategory = new ItemCategory();
        itemCategory.setName("新品类");
        itemCategory.setCreated(new Date());

        List<ItemCategory> existingList = new ArrayList<>();

        when(itemCategoryMapper.list1()).thenReturn(existingList);

        // Act
        String redirect = itemCategoryController.newsCategoryEditPost(model, itemCategory, null, null);

        // Assert
        verify(itemCategoryMapper).insert(itemCategory);
        assertThat(redirect).isEqualTo("redirect:itemCategoryManage_0_0_0");
    }

    @Test
    void testItemCategoryEditPost_WhenNameExists_ShouldRedirectWithoutSave() {
        // Arrange
        ItemCategory itemCategory = new ItemCategory();
        itemCategory.setName("已存在");
        itemCategory.setId(0); // 表示新增

        List<ItemCategory> existingList = new ArrayList<>();
        ItemCategory existing = new ItemCategory();
        existing.setName("已存在");
        existingList.add(existing);

        when(itemCategoryMapper.list1()).thenReturn(existingList);

        // Act
        String redirect = itemCategoryController.newsCategoryEditPost(model, itemCategory, null, null);

        // Assert
        verify(itemCategoryMapper, never()).insert(any(ItemCategory.class));
        assertThat(redirect).isEqualTo("redirect:itemCategoryManage_0_0_0");
    }
}
