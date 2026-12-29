package com.vbs.demo.controller;

import com.vbs.demo.dto.TransferDto;
import com.vbs.demo.models.Transaction;
import com.vbs.demo.models.User;
import com.vbs.demo.repositories.TransactionRepo;
import com.vbs.demo.repositories.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin(origins = "*")
public class TransactionController {
    @Autowired
    UserRepo userRepo;
    @Autowired
    TransactionRepo transactionRepo;
    @Transactional
    @PostMapping("/deposit")
    public String deposit(@RequestBody Transaction obj){
        User user=userRepo.findById(obj.getId())
                .orElseThrow(()->new RuntimeException("not found"));
        double newBalance=user.getBalance()+obj.getAmount();
        user.setBalance(newBalance);
        userRepo.save(user);

        Transaction t = new Transaction();
        t.setAmount(obj.getAmount());
        t.setCurrBalance(newBalance);
        t.setDescription("Rs. " + obj.getAmount() + " Deposit Successful");
        t.setUserId(String.valueOf(user.getId()));
        t.setType("CREDIT");

        transactionRepo.save(t);
        return "Deposit Successfully";
    }
    @Transactional
    @PostMapping("/withdraw")
    public String withdraw(@RequestBody Transaction obj){
        User user=userRepo.findById(obj.getId())
                .orElseThrow(()->new RuntimeException("not found"));
        double newBalance=user.getBalance()-obj.getAmount();
        user.setBalance(newBalance);
        userRepo.save(user);

        Transaction t = new Transaction();
        t.setAmount(obj.getAmount());
        t.setCurrBalance(newBalance);
        t.setDescription("Rs. " + obj.getAmount() + " withdraw Successful");
        t.setUserId(String.valueOf(user.getId()));
        t.setType("DEBIT");

        transactionRepo.save(t);
        return "Withdrawal Successful";
    }
    @Transactional
    @PostMapping("/transfer")
    public String transfer(@RequestBody TransferDto obj){

        User sender=userRepo.findById(obj.getId())
                .orElseThrow(()->new RuntimeException("User not found"));
        User rec=userRepo.findByUsername(obj.getUsername());
        if(obj.getAmount()<1) return "Insufficient Amount";
        if(obj.getUsername()==null) return "receiver not found";
        if(rec.getId()==sender.getId()) return "Self transaction not allowed";
        double sbalance=sender.getBalance()-obj.getAmount();
        if(sbalance<0)return "Insufficient Amount";

        sender.setBalance(sbalance);
        rec.setBalance(obj.getAmount()+rec.getBalance());
        userRepo.save(sender);
        userRepo.save(rec);


        Transaction t1=new Transaction();
        Transaction t2=new Transaction();

        t1.setAmount(obj.getAmount());
        t1.setCurrBalance(sbalance);
        t1.setDescription("Rs. "+obj.getAmount()+" send to "+obj.getUsername());
        t1.setUserId(String.valueOf(sender.getId()));
        t1.setType("DEBIT");

        t2.setAmount(obj.getAmount());
        t2.setCurrBalance(rec.getBalance());
        t2.setDescription("Rs. "+obj.getAmount()+" received from "+obj.getUsername());
        t2.setUserId(String.valueOf(rec.getId()));
        t2.setType("CREDIT");

        transactionRepo.save(t1);
        transactionRepo.save(t2);


        return "Transfer Successfully";
    }

    @GetMapping("/passbook/{id}")
    public List<Transaction> passbook(@PathVariable int id){
        return transactionRepo.findAllByUserId(String.valueOf(id));
    }
}
