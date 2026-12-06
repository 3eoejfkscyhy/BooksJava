package com.books.spring;

import org.junit.jupiter.api.Test;

import com.books.spring.repositories.UserBookRepository;

import jakarta.annotation.Resource;
import jakarta.transaction.Transactional;

@Transactional 
public class IntegrationTests {
    @Resource 
    private UserBookRepository userBookRepository;

    @Test 
    public void Renting_A_Book()
    {

    }
      @Test 
    public void Purchasing_A_Book()
    {

    }
      @Test 
    public void Leaving_A_Review()
    {

    }
      @Test 
    public void Editing_A_Review()
    {

    }
      @Test 
    public void Book_free_trial_create()
    {

    }
      @Test 
    public void RunOutFreeTrial()
    {

    }
    
}
