package com.example.demo.notification.mapper;

import com.example.demo.notification.dto.NotificationView;
import com.example.demo.notification.entity.Notification;
import com.example.demo.shared.util.TimeUtils;
import org.springframework.stereotype.Component;

@Component
public class NotificationMapper {

    public NotificationView toView(Notification notification) {
        NotificationView view = new NotificationView();
        view.setId(notification.getId());
        view.setMessage(notification.getMessage());
        view.setLink(notification.getLink());
        view.setRead(notification.isRead());
        view.setTypeLabel(notification.getType().getLabel());
        view.setTypeKey(notification.getType().getKey());
        view.setTypeIcon(notification.getType().getIcon());
        if (notification.getActor() != null) {
            view.setActorName(notification.getActor().getName());
            view.setActorInitials(notification.getActor().getInitials());
            view.setActorColor(notification.getActor().getAvatarColor());
        }
        view.setCreatedAtLabel(TimeUtils.relative(notification.getCreatedAt()));
        return view;
    }
}
