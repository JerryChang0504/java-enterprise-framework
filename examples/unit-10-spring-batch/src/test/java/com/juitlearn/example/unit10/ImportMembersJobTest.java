package com.juitlearn.example.unit10;

import static org.assertj.core.api.Assertions.assertThat;

import com.juitlearn.example.unit10.entity.MemberRecord;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.core.explore.JobExplorer;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

/**
 * Spring Batch 測試：應用啟動時 Job 會自動執行一次，這裡檢查執行結果與處理規則。
 */
@SpringBootTest
@ExtendWith(OutputCaptureExtension.class)
class ImportMembersJobTest {

    /** 用來查詢已執行過的 Job 紀錄（存在記憶體 H2 的 Batch 中繼資料表）。 */
    @Autowired
    private JobExplorer jobExplorer;

    /** 被測的處理器（去空白、Email 轉小寫）。 */
    @Autowired
    private ItemProcessor<MemberRecord, MemberRecord> memberProcessor;

    /** Job 要成功完成（COMPLETED），讀、寫都是 3 筆（CSV 有 3 筆資料，標題列被跳過）。 */
    @Test
    void jobCompletesAndProcessesThreeRecords() {
        List<org.springframework.batch.core.JobInstance> instances =
                jobExplorer.getJobInstances("importMembersJob", 0, 1);
        assertThat(instances).hasSize(1);

        JobExecution execution = jobExplorer.getJobExecutions(instances.get(0)).get(0);
        assertThat(execution.getStatus()).isEqualTo(BatchStatus.COMPLETED);

        StepExecution step = execution.getStepExecutions().iterator().next();
        assertThat(step.getReadCount()).isEqualTo(3);
        assertThat(step.getWriteCount()).isEqualTo(3);
    }

    /**
     * chunk 大小是 2，所以 3 筆資料會分成「2 筆 + 1 筆」兩個批次寫入。
     *
     * @param output 被捕捉的標準輸出
     */
    @Test
    void writesInChunksOfTwoThenOne(CapturedOutput output) {
        assertThat(output.getOut()).contains("[Batch] 本批次寫入筆數：2").contains("[Batch] 本批次寫入筆數：1");
    }

    /**
     * 處理器會去掉姓名前後空白，並把 Email 轉成小寫。
     *
     * @throws Exception 處理器拋出的例外
     */
    @Test
    void processorTrimsAndLowercases() throws Exception {
        MemberRecord in = new MemberRecord();
        in.setName("  王小明 ");
        in.setEmail("  WANG@Example.COM ");

        MemberRecord out = memberProcessor.process(in);

        assertThat(out.getName()).isEqualTo("王小明");
        assertThat(out.getEmail()).isEqualTo("wang@example.com");
    }
}
