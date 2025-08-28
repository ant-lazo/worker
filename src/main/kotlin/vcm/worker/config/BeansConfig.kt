package vcm.worker.config

import org.springframework.amqp.core.Binding
import org.springframework.amqp.core.BindingBuilder
import org.springframework.amqp.core.DirectExchange
import org.springframework.amqp.core.Queue
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter
import org.springframework.amqp.support.converter.MessageConverter
import org.springframework.amqp.rabbit.connection.ConnectionFactory
import org.springframework.amqp.rabbit.core.RabbitTemplate
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class BeansConfig(
    @Value("\${app.rabbit.exchange}") private val exchangeName: String,
    @Value("\${app.rabbit.downloadedQueue}") private val downloadedQueueName: String,
    @Value("\${app.rabbit.downloadedRoutingKey}") private val downloadedRoutingKey: String
) {

    @Bean fun exchange() = DirectExchange(exchangeName)

    @Bean
    fun jacksonMessageConverter(): MessageConverter = Jackson2JsonMessageConverter()

    @Bean
    fun rabbitTemplate(cf: ConnectionFactory, conv: MessageConverter) =
        RabbitTemplate(cf).apply { messageConverter = conv }

    @Bean // factory por defecto para @RabbitListener
    fun rabbitListenerContainerFactory(cf: ConnectionFactory, conv: MessageConverter) =
        SimpleRabbitListenerContainerFactory().apply {
            setConnectionFactory(cf)
            setMessageConverter(conv)
        }

    @Bean fun downloadedQueue() = Queue(downloadedQueueName, true)

    @Bean
    fun downloadedBinding(): Binding =
        BindingBuilder.bind(downloadedQueue())
            .to(exchange())
            .with(downloadedRoutingKey)

}