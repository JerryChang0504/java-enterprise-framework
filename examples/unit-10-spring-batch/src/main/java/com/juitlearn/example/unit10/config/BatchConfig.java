package com.juitlearn.example.unit10.config;

import com.juitlearn.example.unit10.entity.MemberRecord;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.batch.item.file.mapping.BeanWrapperFieldSetMapper;
import org.springframework.batch.item.file.mapping.DefaultLineMapper;
import org.springframework.batch.item.file.transform.DelimitedLineTokenizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.transaction.PlatformTransactionManager;

import java.util.ArrayList;
import java.util.List;

/**
 * 最經典的 Spring Batch 三步驟：
 * Reader（讀 CSV）-> Processor（轉成大寫示範轉換）-> Writer（這裡簡化成印到 Console，
 * 實務上通常會換成寫進資料庫的 JdbcBatchItemWriter）。
 */
@Configuration
public class BatchConfig {

    @Bean
    public FlatFileItemReader<MemberRecord> memberReader() {
        DefaultLineMapper<MemberRecord> lineMapper = new DefaultLineMapper<>();

        DelimitedLineTokenizer tokenizer = new DelimitedLineTokenizer();
        tokenizer.setNames("name", "email");
        lineMapper.setLineTokenizer(tokenizer);

        BeanWrapperFieldSetMapper<MemberRecord> fieldSetMapper = new BeanWrapperFieldSetMapper<>();
        fieldSetMapper.setTargetType(MemberRecord.class);
        lineMapper.setFieldSetMapper(fieldSetMapper);

        return new FlatFileItemReaderBuilder<MemberRecord>()
                .name("memberReader")
                .resource(new ClassPathResource("members.csv"))
                .linesToSkip(1)
                .lineMapper(lineMapper)
                .build();
    }

    @Bean
    public ItemProcessor<MemberRecord, MemberRecord> memberProcessor() {
        return member -> {
            // 示範轉換：把姓名前後空白去掉、email 轉小寫
            member.setName(member.getName().trim());
            member.setEmail(member.getEmail().trim().toLowerCase());
            return member;
        };
    }

    @Bean
    public ItemWriter<MemberRecord> memberWriter() {
        List<MemberRecord> processed = new ArrayList<>();
        return chunk -> {
            chunk.forEach(processed::add);
            System.out.println("[Batch] 本批次寫入筆數：" + chunk.size());
            chunk.forEach(member -> System.out.println("[Batch] -> " + member));
        };
    }

    @Bean
    public Step importMembersStep(JobRepository jobRepository,
                                   PlatformTransactionManager transactionManager,
                                   FlatFileItemReader<MemberRecord> memberReader,
                                   ItemProcessor<MemberRecord, MemberRecord> memberProcessor,
                                   ItemWriter<MemberRecord> memberWriter) {
        return new StepBuilder("importMembersStep", jobRepository)
                .<MemberRecord, MemberRecord>chunk(2, transactionManager)
                .reader(memberReader)
                .processor(memberProcessor)
                .writer(memberWriter)
                .build();
    }

    @Bean
    public Job importMembersJob(JobRepository jobRepository, Step importMembersStep) {
        return new JobBuilder("importMembersJob", jobRepository)
                .start(importMembersStep)
                .build();
    }
}
