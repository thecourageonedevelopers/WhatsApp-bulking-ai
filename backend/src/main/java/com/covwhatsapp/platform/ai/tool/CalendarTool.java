package com.covwhatsapp.platform.ai.tool;

import com.covwhatsapp.platform.ai.model.AgentExecutionContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Slf4j
@Service
public class CalendarTool implements Tool {

    @Override
    public String name() {
        return "check_calendar";
    }

    @Override
    public String execute(AgentExecutionContext context, String input) {
        LocalDate today = LocalDate.now();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("EEEE, MMM d");
        List<String> slots = IntStream.rangeClosed(1, 5)
                .mapToObj(i -> today.plusDays(i).format(fmt) + " — 10:00 AM, 2:00 PM, 4:00 PM")
                .collect(Collectors.toList());
        return String.join("\n", slots);
    }
}
